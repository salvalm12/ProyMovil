@Composable
fun DiceWithButtonAndImage(modifier: Modifier = Modifier) {
    var diceOne by remember { mutableIntStateOf(R.drawable.dice_1) }
    var diceTwo by remember { mutableIntStateOf(R.drawable.dice_1) }

    Column( modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally ) {
        
         Row( horizontalArrangement = Arrangement.spacedBy(16.dp),
              verticalAlignment = Alignment.CenterVertically ) {
                
         Image( painter = painterResource(id = diceOne), contentDescription = "Primer dado" )
         Image( painter = painterResource(id = diceTwo), contentDescription = "Segundo dado" ) }
          
          
      Button( 
        onClick = { 
            diceOne = getRandomDiceImage()
            diceTwo = getRandomDiceImage() },
            modifier = Modifier.padding(top = 16.dp) ) {
                 Text("Lanzar")
                  }
        }
    } 
    
private fun getRandomDiceImage(): Int {
     return when ((1..6).random()) {
         1 -> R.drawable.dice_1
         2 -> R.drawable.dice_2
         3 -> R.drawable.dice_3
         4 -> R.drawable.dice_4
         5 -> R.drawable.dice_5
         else -> R.drawable.dice_6 
         } 
         
    }