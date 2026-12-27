// En lite mer "Scala-idiomatisk" specifikation av extentaproblemet 2016-08-24

import scala.collection.mutable.ArrayBuffer // import is not required for the exam
 
case class WorkPeriod(task: String, hour: Int, length: Int):
  def collidesWith(wp: WorkPeriod): Boolean = ???
    
  def compareTo(wp: WorkPeriod): Int = ???
  
  override def toString = ???

class WorkPeriodList:
  def add(task: String, hour: Int, length: Int): Unit = ???
  
  def toSortedVector: Vector[WorkPeriod] = ???

class Worker(val name: String, val times: Vector[WorkPeriod]):
  def schedule(nbr: Int): Unit = ???  
  
  def isScheduled(nbr: Int): Boolean = ???
  
  def canWork(nbr: Int): Boolean = ???

class TimePlanner(private val times: Vector[WorkPeriod]): 
  def addWorker(name: String): Boolean = ???
  
  def scheduleWorker(name: String, nbr: Int): Unit = ???
  
  def availableTimes: Vector[WorkPeriod] = ???

object Test: 
  def main(args: Array[String]) =
    val wpl = new WorkPeriodList
    wpl.add("Clean restrooms", 17, 2)  // 0
    wpl.add("Vakta entren", 17, 3)     // 1
    wpl.add("Pick up trash", 18, 1)     // 2
    wpl.add("Pick up trash", 19, 1)     // 3
    wpl.add("Clean restrooms", 19, 2)  // 4
    wpl.add("Vakta entren", 20, 2)     // 5
    wpl.add("Pick up trash", 22, 1)     // 6
    val times = wpl.toSortedVector

    println(times.mkString("ARBETSPASS:\n ","\n  ","\n"))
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
