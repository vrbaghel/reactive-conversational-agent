import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model.HttpResponse
import akka.http.scaladsl.model.StatusCodes
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.BeforeAndAfterAll
import scala.concurrent.ExecutionContext
import scala.concurrent.duration.DurationInt
import scala.concurrent.duration.Duration
import akka.testkit.TestKit
import com.services.LLM

class LLMTest
    extends AnyWordSpec
    with Matchers
    with ScalaFutures
    with BeforeAndAfterAll {

  implicit val system: ActorSystem = ActorSystem("MySystem")
  implicit val ec: ExecutionContext = system.dispatcher

  override def afterAll(): Unit = {
    TestKit.shutdownActorSystem(system)
  }

  "The LLM" should {
    "return an InternalServerError HttpResponse when the query is processed with an error" in {
      val query = "cause error"
      LLM.handleQuery(query).futureValue shouldBe a[HttpResponse]
      LLM.handleQuery(query).futureValue.status shouldBe StatusCodes.InternalServerError
    }
  }
}

