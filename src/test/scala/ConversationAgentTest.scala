import akka.actor.ActorSystem
import akka.http.scaladsl.model.HttpResponse
import akka.http.scaladsl.model.StatusCodes
import akka.testkit.TestKit
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AsyncWordSpecLike
import org.scalatest.BeforeAndAfterAll
import scala.concurrent.ExecutionContext
import scala.concurrent.Future
import com.conversation.agent.ConversationAgent
import com.conversation.agent.ConversationMessage
import com.conversation.agent.ConversationMetadata

class ConversationAgentTest
    extends TestKit(ActorSystem("ConversationAgentTest"))
    with AsyncWordSpecLike
    with Matchers
    with ScalaFutures
    with BeforeAndAfterAll {

  implicit val ec: ExecutionContext = system.dispatcher

  override def afterAll(): Unit = {
    TestKit.shutdownActorSystem(system)
  }

  "ConversationAgent" should {
    "handle generate correct response" in {
      val initialPrompt = "Hello, how are you?"
      val maxIterations = 3

      val responseFuture: Future[HttpResponse] =
        ConversationAgent.startAutomatedConversation(initialPrompt, maxIterations)

      responseFuture.map { response =>
        response.status shouldEqual StatusCodes.OK
        response.entity.toString should include("text/plain; charset=UTF-8")
      }
    }
  }
}
