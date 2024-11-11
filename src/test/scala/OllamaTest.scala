import akka.actor.ActorSystem
import akka.http.scaladsl.model.{HttpResponse, StatusCodes}
import akka.testkit.TestKit
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AsyncWordSpecLike
import org.scalatest.BeforeAndAfterAll

import scala.concurrent.{ExecutionContext, Future}
import com.services.Ollama

class OllamaTest
    extends TestKit(ActorSystem("OllamaTest"))
    with AsyncWordSpecLike
    with Matchers
    with ScalaFutures
    with BeforeAndAfterAll {

  implicit val ec: ExecutionContext = system.dispatcher

  override def afterAll(): Unit = {
    TestKit.shutdownActorSystem(system)
  }

  "Ollama" should {
    "return an InternalServerError HttpResponse when an exception is thrown" in {
      // Assuming we can mock or simulate an exception scenario
      val query = "cause error"
      Ollama.handleQuery(query).map { response =>
        response.status shouldEqual StatusCodes.InternalServerError
        // Additional assertions for the error message can be added here
      }
    }
  }
}

