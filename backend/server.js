const express = require('express');
const app = express();
app.use(express.json());

const PORT = process.env.PORT || 3000;

let services = [
  { id: 1, remote_id: "srv-1", name: "Corte de cabello", price: 15.0, duration_min: 30, active: true, updated_at: Date.now() },
  { id: 2, remote_id: "srv-2", name: "Corte + Barba", price: 25.0, duration_min: 45, active: true, updated_at: Date.now() },
  { id: 3, remote_id: "srv-3", name: "Tinte / Color", price: 40.0, duration_min: 60, active: true, updated_at: Date.now() },
  { id: 4, remote_id: "srv-4", name: "Perfilado de barba", price: 10.0, duration_min: 20, active: true, updated_at: Date.now() }
];

let appointments = [];

// GET /services
app.get('/services', (req, res) => {
  res.json(services.filter(s => s.active));
});

// POST /services
app.post('/services', (req, res) => {
  const { name, price, duration_min } = req.body;
  const newService = {
    id: services.length + 1,
    remote_id: `srv-${Date.now()}`,
    name,
    price,
    duration_min,
    active: true,
    updated_at: Date.now()
  };
  services.push(newService);
  res.status(201).json(newService);
});

// PUT /services/:id
app.put('/services/:id', (req, res) => {
  const service = services.find(s => s.remote_id === req.params.id || s.id.toString() === req.params.id);
  if (!service) return res.status(404).json({ error: 'Service not found' });

  Object.assign(service, req.body, { updated_at: Date.now() });
  res.json(service);
});

// DELETE /services/:id
app.delete('/services/:id', (req, res) => {
  const service = services.find(s => s.remote_id === req.params.id || s.id.toString() === req.params.id);
  if (!service) return res.status(404).json({ error: 'Service not found' });

  service.active = false;
  service.updated_at = Date.now();
  res.status(204).send();
});

// GET /appointments
app.get('/appointments', (req, res) => {
  const { date } = req.query;
  if (date) {
    return res.json(appointments.filter(a => a.date === date));
  }
  res.json(appointments);
});

// GET /appointments/:id
app.get('/appointments/:id', (req, res) => {
  const appt = appointments.find(a => a.remote_id === req.params.id || a.id.toString() === req.params.id);
  if (!appt) return res.status(404).json({ error: 'Appointment not found' });
  res.json(appt);
});

// POST /appointments
app.post('/appointments', (req, res) => {
  const { service, addons, customer_name, attention_type, date, time, total_price } = req.body;

  const busy = appointments.some(a => a.date === date && a.time === time && (a.status === 'PENDING' || a.status === 'CONFIRMED'));
  if (busy) {
    return res.status(409).json({ error: 'Slot taken' });
  }

  const newApp = {
    id: appointments.length + 1,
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
  appointments.push(newApp);
  res.status(201).json(newApp);
});

// PUT /appointments/:id
app.put('/appointments/:id', (req, res) => {
  const appt = appointments.find(a => a.remote_id === req.params.id || a.id.toString() === req.params.id);
  if (!appt) return res.status(404).json({ error: 'Appointment not found' });

  const { date, time } = req.body;
  if (date && time) {
    const busy = appointments.some(a => a.remote_id !== req.params.id && a.date === date && a.time === time && (a.status === 'PENDING' || a.status === 'CONFIRMED'));
    if (busy) return res.status(409).json({ error: 'Slot taken' });
  }

  Object.assign(appt, req.body, { updated_at: Date.now() });
  res.json(appt);
});

// PATCH /appointments/:id/status
app.patch('/appointments/:id/status', (req, res) => {
  const appt = appointments.find(a => a.remote_id === req.params.id || a.id.toString() === req.params.id);
  if (!appt) return res.status(404).json({ error: 'Appointment not found' });

  appt.status = req.body.status;
  appt.updated_at = Date.now();
  res.json(appt);
});

// GET /sync
app.get('/sync', (req, res) => {
  const since = parseInt(req.query.since || '0', 10);
  const updatedServices = services.filter(s => s.updated_at >= since);
  const updatedAppointments = appointments.filter(a => a.updated_at >= since);

  res.json({
    services: updatedServices,
    appointments: updatedAppointments,
    server_time: Date.now()
  });
});

app.listen(PORT, () => {
  console.log(`TurnoFácil REST API backend running on port ${PORT}`);
});
