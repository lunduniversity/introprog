object Match:
  def main(args: Array[String]): Unit =
    val favorite = if args.length > 0 then args(0) else "celery"
    println("Your favorite vegetable: " + favorite)
    val firstChar = favorite.toLowerCase.charAt(0)
    val meThink = firstChar match
      case 'g' => "cucumber is tasty!"
      case 't' => "tomato is tasty!" 
      case 'b' => "broccoli is tasty!"
      case  _  =>  s"$favorite is less tasty..."
    println(s"I think that $meThink")
