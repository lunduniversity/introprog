// A Java-oriented Scala implementation of external-solution 2016-08-24

import scala.collection.mutable.ArrayBuffer // import is not required for the exam
 
class WorkPeriod(private val task: String, private val hour: Int, length: Int):
  private val start: Int = hour
  private val finish: Int = hour + length

  def collidesWith(wp: WorkPeriod): Boolean = wp.start < finish && wp.finish > start 
    
  def compareTo(wp: WorkPeriod): Int =
    val timeResult = start - wp.start
    if timeResult == 0 then task.compareTo(wp.task) else timeResult
  override def toString = s"$task $start-$finish"

class WorkPeriodList:
  private val times: ArrayBuffer[WorkPeriod] = ArrayBuffer.empty
  
  def add(task: String, hour: Int, length: Int): Unit =
    val wp = new WorkPeriod(task, hour, length)
    var (i, foundGreater) = (0, false)
    while !foundGreater && i < times.size do
      if times(i).compareTo(wp) > 0 then foundGreater = true
      else i += 1
    times.insert(i, wp)
  
  def toSortedArray: Array[WorkPeriod] = times.toArray 

class Worker(val name: String, private val times: Array[WorkPeriod]):
  private val scheduled = Array.fill(times.size)(false)
  
  def schedule(nbr: Int): Unit = scheduled.update(nbr, true)  
  
  def isScheduled(nbr: Int): Boolean = scheduled(nbr)
  
  def canWork(nbr: Int): Boolean =
    var (i, foundCollision) = (0, false)
    while !foundCollision && i < times.size do
      if scheduled(i) && times(i).collidesWith(times(nbr)) && i != nbr then 
        foundCollision = true
      else i += 1
    !foundCollision

class TimePlanner(private val times: Array[WorkPeriod]): 
  private val persons: ArrayBuffer[Worker] = ArrayBuffer.empty
  
  def addWorker(name: String): Boolean =
    val workerOpt = persons.find(w => w.name == name)
    if workerOpt.isEmpty then persons.append(new Worker(name, times))
    workerOpt.isDefined 
  
  def scheduleWorker(name: String, nbr: Int): Unit =
    val workerOpt = persons.find(w => w.name == name)
    workerOpt.foreach{ worker => 
      val nbrIsFree = persons.forall(w => !w.isScheduled(nbr))
      if nbrIsFree && worker.canWork(nbr) then worker.schedule(nbr)
    }    
  
  def availableTimes: ArrayBuffer[WorkPeriod] =
    val result: ArrayBuffer[WorkPeriod] = ArrayBuffer.empty
    for i <- times.indices do
      if !persons.exists(_ isScheduled i) then
        result.append(times(i))
    result

object Test: //test program, not included in the exam but can help with thinking about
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
