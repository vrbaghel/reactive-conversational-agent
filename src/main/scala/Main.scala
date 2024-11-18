import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.settings.ServerSettings
import akka.stream.Materializer
import akka.util.Timeout

import scala.concurrent.ExecutionContextExecutor
import com.server.Routes.routes

import scala.concurrent.duration.DurationInt
import scala.concurrent.duration.Duration
import config.AppConfig.httpServerHost
import config.AppConfig.httpServerPort
import logger.AppLogger

object Main extends App {
  // init logger
  AppLogger.init()
  val LOGGER = AppLogger.logger
  implicit val system: ActorSystem = ActorSystem("MySystem")
  implicit val materializer: Materializer = Materializer(system)
  implicit val executionContext: ExecutionContextExecutor = system.dispatcher

  // Bind server to localhost:8080
  Http().newServerAt(httpServerHost, httpServerPort)
    .bind(routes).onComplete {
    case scala.util.Success(binding) =>
      LOGGER.info(s"Server running at http://${binding.localAddress.getHostName}:${binding.localAddress.getPort}/")
    case scala.util.Failure(ex) =>
      LOGGER.error(s"Failed to bind server: ${ex.getMessage}")
      system.terminate()
  }
}
