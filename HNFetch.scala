//> using dep "com.softwaremill.sttp.client4::core::4.0.13"
//> using dep "com.lihaoyi::upickle::3.3.1"

import sttp.client4.quick._
import sttp.client4.Response
import upickle.default._
import scala.util.{Failure, Success, Try}

// Get Hacker News items

object HNFetch {

  private val baseHNURL = "https://hacker-news.firebaseio.com/v0/"

  type HNUserID = String
  type HNItemID = Int

  val HNMissingItemID : HNItemID = -1
  val HNMissingUserID : HNUserID = ""

  case class HNUser (
                    id : HNUserID, // The user's unique username. Case-sensitive. Required.
                    //delay : Int, // Delay in minutes between a comment's creation and its visibility to other users.
                    created : Int, // Creation date of the user, in Unix Time.
                    karma : Int, // The user's karma.
                    about : String, // The user's optional self-description. HTML.
                    submitted : List[HNItemID] ) // List of the user's stories, polls and comments.

  object HNUser {
    implicit val rw: ReadWriter[HNUser] = macroRW
  }

  // These functions construct the url for various api queries
  private def getUserURL(userId: HNUserID) = s"${baseHNURL}user/$userId.json"

  private def getItemURL(itemId: HNItemID) = s"${baseHNURL}item/$itemId.json"

  private val getTopItemsURL = s"${baseHNURL}topstories.json"

  private val getMaxItemURL = s"${baseHNURL}maxitem.json"

  case class HNItem(
                     id : HNItemID, // The item's unique id.
                     deleted : Boolean = false, // true if the item is deleted.
                     `type` : String, // The type of item. One of "job", "story", "comment", "poll", or "pollopt".
                     by : HNUserID = HNMissingUserID, // The username of the item's author.
                     time : Int, // Creation date of the item, in Unix Time.
                     text : String = "", // The comment, story or poll text. HTML.
                     dead : Boolean = false, // true if the item is dead.
                     parent : HNItemID = HNMissingItemID, // The comment's parent: either another comment or the relevant story.
                     poll : HNItemID = HNMissingItemID, // The pollopt's associated poll.
                     kids : List[HNItemID] = List(), // The ids of the item's comments, in ranked display order.
                     url : String = "", // The URL of the story.
                     score : Int = -1, // The story's score, or the votes for a pollopt.
                     title : String = "", // The title of the story, poll or job.
                     parts : List[HNItemID] = List(), // A list of related pollopts, in display order.
                     descendants : Int = 0 // In the case of stories or polls, the total comment count.
                   )

  object HNItem {
    implicit val rw: ReadWriter[HNItem] = macroRW
  }

  // Get user details. This is a blocking call
  def getUserSync(userID: HNUserID) : Either[String, HNUser] = {
    val url = getUserURL(userID)
    hnRequestSync[HNUser](url)
  }

  // Get Item details. This is a blocking call
  def getItemSync(itemId: HNItemID) : Either[String, HNItem] = {
    val url = getItemURL(itemId)
    hnRequestSync[HNItem](url)
  }

  type HNItemIDList = List[HNItemID]

  // Get the ids of the top items. This is a blocking call
  def getTopItemsSync(): Either[String, HNItemIDList] = {
    hnRequestSync[HNItemIDList](getTopItemsURL)
  }

  // Get max item. This is a blocking call
  def getMaxItemSync(): Either[String, HNItemID] = {
    hnRequestSync[HNItemID](getMaxItemURL)
  }

  // Executes the API request. We need a upickle.Reader for the type T so it can be parsed
  // on receipt
  def hnRequestSync[T](url: String)(implicit r: Reader[T]) : Either[String, T] = {

    println(s"url get on thread ${Thread.currentThread().getName}")

    // Using sttp synchronous backend (quickRequest)
    // The default backend is implicit in 'quick' import usually, or we can use quickRequest directly
    
    val request = quickRequest.get(uri"$url")

    Try(request.send()) match {

      case Success(response) =>
        if (response.code.isSuccess) {
           // sttp body is usually Either[String, String] or just String depending on request definition.
           // quickRequest defaults to String body.
           Try(read[T](response.body)) match {
            case Success(good) if good == null =>
               Left("Not found")
            case Success(good) =>
              println(s"got url on thread ${Thread.currentThread().getName}")
              Right(good)
            case Failure(e) =>
              Left(s"Failed to read ${e.getMessage}")
           }
        } else {
           Left(s"Failed to retrieve $url code: ${response.code}")
        }
      case Failure(err) =>
        Left(s"Failed to retrieve $url error: ${err.getMessage}")

    }
  }

}
