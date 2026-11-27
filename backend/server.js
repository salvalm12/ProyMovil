const express = require('express');
const fs = require('fs');
const path = require('path');

const app = express();
app.use(express.json());

const PORT = process.env.PORT || 3000;
// DATA_DIR permite guardar el archivo en un disco persistente de la nube (p. ej. /var/data en Render).
const DB_FILE = path.join(process.env.DATA_DIR || __dirname, 'database.json');

const initialServices = [
  { id: 1, remote_id: "srv-1", name: "Corte de cabello", price: 150.0, duration_min: 30, active: true, updated_at: Date.now() },
  { id: 2, remote_id: "srv-2", name: "Corte + barba", price: 220.0, duration_min: 45, active: true, updated_at: Date.now() },
  { id: 3, remote_id: "srv-3", name: "Diseño de ceja", price: 60.0, duration_min: 15, active: true, updated_at: Date.now() },
  { id: 4, remote_id: "srv-4", name: "Tinte", price: 380.0, duration_min: 60, active: true, updated_at: Date.now() },
  { id: 5, remote_id: "srv-5", name: "Tratamiento capilar", price: 250.0, duration_min: 40, active: true, updated_at: Date.now() }
];

let db = {
  services: initialServices,
  appointments: []
};

function loadDatabase() {
  try {
    if (fs.existsSync(DB_FILE)) {
      const data = fs.readFileSync(DB_FILE, 'utf8');
      db = JSON.parse(data);
    } else {
      saveDatabase();
    }
  } catch (e) {
    console.error("Error reading database.json, using defaults:", e);
  }
}

function saveDatabase() {
  try {
    fs.writeFileSync(DB_FILE, JSON.stringify(db, null, 2), 'utf8');
  } catch (e) {
    console.error("Error writing database.json:", e);
  }
}

loadDatabase();

const nextId = (list) => list.reduce((max, item) => Math.max(max, item.id || 0), 0) + 1;
const findByIdOrRemote = (list, id) => list.find(x => x.remote_id === id || String(x.id) === id);
const isActive = (a) => a.status === 'PENDING' || a.status === 'CONFIRMED';

// GET / — verificación de salud (la usan Render/Railway para saber si el servicio está vivo)
app.get('/', (req, res) => {
  res.json({ name: 'TurnoFacil API', status: 'ok', server_time: Date.now() });
});

// GET /services
app.get('/services', (req, res) => {
  res.json(db.services.filter(s => s.active));
});

// POST /services
app.post('/services', (req, res) => {
  const { name, price, duration_min } = req.body;
  if (!name || !(price > 0) || !(duration_min > 0)) {
    return res.status(400).json({ error: 'name, price and duration_min are required' });
  }
  const newService = {
    id: nextId(db.services),
    remote_id: `srv-${Date.now()}`,
    name,
    price,
    duration_min,
    active: true,
    updated_at: Date.now()
  };
  db.services.push(newService);
  saveDatabase();
  res.status(201).json(newService);
});

// PUT /services/:id
app.put('/services/:id', (req, res) => {
  const service = findByIdOrRemote(db.services, req.params.id);
  if (!service) return res.status(404).json({ error: 'Service not found' });

  // Solo campos editables: nunca se sobrescriben id ni remote_id con los del cliente.
  const { name, price, duration_min, active } = req.body;
  if (name !== undefined) service.name = name;
  if (price !== undefined) service.price = price;
  if (duration_min !== undefined) service.duration_min = duration_min;
  if (active !== undefined) service.active = active;
  service.updated_at = Date.now();
  saveDatabase();
  res.json(service);
});

// DELETE /services/:id
app.delete('/services/:id', (req, res) => {
  const service = findByIdOrRemote(db.services, req.params.id);
  if (!service) return res.status(404).json({ error: 'Service not found' });

  service.active = false;
  service.updated_at = Date.now();
  saveDatabase();
  res.status(204).send();
});

// GET /appointments
app.get('/appointments', (req, res) => {
  const { date } = req.query;
  if (date) {
    return res.json(db.appointments.filter(a => a.date === date));
  }
  res.json(db.appointments);
});

// GET /appointments/:id
app.get('/appointments/:id', (req, res) => {
  const appt = findByIdOrRemote(db.appointments, req.params.id);
  if (!appt) return res.status(404).json({ error: 'Appointment not found' });
  res.json(appt);
});

// POST /appointments
app.post('/appointments', (req, res) => {
  const { service, addons, customer_name, attention_type, date, time, total_price } = req.body;

  if (!service || !customer_name || !date || !time) {
    return res.status(400).json({ error: 'service, customer_name, date and time are required' });
  }

  const busy = db.appointments.some(a => a.date === date && a.time === time && isActive(a));
  if (busy) {
    return res.status(409).json({ error: 'Slot taken' });
  }

  const newApp = {
    id: nextId(db.appointments),
    remote_id: `apt-${Date.now()}`,
    service,
    addons: addons || [],
    customer_name,
    attention_type,
    date,
    time,
    status: 'PENDING',
    total_price,
    updated_at: Date.now()
  };
  db.appointments.push(newApp);
  saveDatabase();
  res.status(201).json(newApp);
});

// PUT /appointments/:id
app.put('/appointments/:id', (req, res) => {
  const appt = findByIdOrRemote(db.appointments, req.params.id);
  if (!appt) return res.status(404).json({ error: 'Appointment not found' });

  const { date, time, status, customer_name, attention_type, addons, total_price } = req.body;
  const newDate = date || appt.date;
  const newTime = time || appt.time;
  const newStatus = status || appt.status;

  // El horario solo se valida si la cita sigue activa; se excluye la propia cita.
  if (isActive({ status: newStatus })) {
    const busy = db.appointments.some(a => a !== appt && a.date === newDate && a.time === newTime && isActive(a));
    if (busy) return res.status(409).json({ error: 'Slot taken' });
  }

  appt.date = newDate;
  appt.time = newTime;
  appt.status = newStatus;
  if (customer_name !== undefined) appt.customer_name = customer_name;
  if (attention_type !== undefined) appt.attention_type = attention_type;
  if (addons !== undefined) appt.addons = addons;
  if (total_price !== undefined) appt.total_price = total_price;
  appt.updated_at = Date.now();
  saveDatabase();
  res.json(appt);
});

// PATCH /appointments/:id/status
app.patch('/appointments/:id/status', (req, res) => {
  const appt = findByIdOrRemote(db.appointments, req.params.id);
  if (!appt) return res.status(404).json({ error: 'Appointment not found' });
  if (!['PENDING', 'CONFIRMED', 'CANCELED'].includes(req.body.status)) {
    return res.status(400).json({ error: 'status must be PENDING, CONFIRMED or CANCELED' });
  }

  appt.status = req.body.status;
  appt.updated_at = Date.now();
  saveDatabase();
  res.json(appt);
});

// GET /sync
app.get('/sync', (req, res) => {
  const since = parseInt(req.query.since || '0', 10);
  const updatedServices = db.services.filter(s => s.updated_at >= since);
  const updatedAppointments = db.appointments.filter(a => a.updated_at >= since);

  res.json({
    services: updatedServices,
    appointments: updatedAppointments,
    server_time: Date.now()
  });
});

app.listen(PORT, () => {
  console.log(`TurnoFácil REST API backend running on port ${PORT}`);
});
