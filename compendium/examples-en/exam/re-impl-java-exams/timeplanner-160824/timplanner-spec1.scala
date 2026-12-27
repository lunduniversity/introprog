// A Java-oriented Scala specification of external-solution 2016-08-24

import scala.collection.mutable.ArrayBuffer // import is not required for the exam

class WorkPeriod(private val task: String, private val hour: Int, length: Int):
  def collidesWith(wp: WorkPeriod): Boolean = ???
    
  def compareTo(wp: WorkPeriod): Int =  ???
  
  override def toString = ???

class WorkPeriodList:
  def add(task: String, hour: Int, length: Int): Unit =  ???
  
  def toSortedArray: Array[WorkPeriod] = ???

class Worker(val name: String, private val times: Array[WorkPeriod]):
  def schedule(nbr: Int): Unit = ???  
  
  def isScheduled(nbr: Int): Boolean = ???
  
  def canWork(nbr: Int): Boolean = ???

class TimePlanner(private val times: Array[WorkPeriod]): 
  def addWorker(name: String): Boolean = ???
  
  def scheduleWorker(name: String, nbr: Int): Unit = ???
  
  def availableTimes: ArrayBuffer[WorkPeriod] = ???

object Test { //test program, not included in the exam but can help with thinking about
  def main(args: Array[String]) =
    val wpl = new WorkPeriodList
    wpl.add("Clean restrooms", 17, 2)  // 0
    wpl.add("Vakta entren", 17, 3)     // 1
    wpl.add("Pick up trash", 18, 1)     // 2
    wpl.add("Pick up trash", 19, 1)     // 3
    wpl.add("Clean restrooms", 19, 2)  // 4
    wpl.add("Vakta entren", 20, 2)     // 5
    wpl.add("Pick up trash", 22, 1)     // 6
    val times = wpl.toSortedArray

    println(times.mkString("ARBETSPASS:\n  ","\n ","\n"))
    val planner = new TimePlanner(times)

    def showAvailable(head: String) = 
      println(planner.availableTimes.mkString(s"$head:\n ","\n ", "\n"))
      
    showAvailable("FREE before allocation:")

    val allocation = Map(
      "Ingert" -> Vector(0,3), 
      "Jessica" -> Vector(1,6), 
      "Joey" -> Vector(2), 
      "Kim" -> Vector(5)
    )

    allocation.foreach { tuple2 =>
      val (name, nbrs) = tuple2
      planner.addWorker(name)
      nbrs.foreach(nbr => planner.scheduleWorker(name, nbr))
    }
 
    showAvailable("LEDIGA efter allokering:")
}