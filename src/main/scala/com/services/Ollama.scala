package com.services

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model.ContentTypes
import akka.http.scaladsl.model.HttpEntity
import akka.http.scaladsl.model.HttpMethods
import akka.http.scaladsl.model.HttpRequest
import akka.http.scaladsl.model.HttpResponse
import akka.http.scaladsl.model.StatusCodes
import akka.util.ByteString
import config.AppConfig.ollamaHost
import config.AppConfig.ollamaModel
import config.AppConfig.ollamaRequestTimeoutSeconds
import io.github.ollama4j.OllamaAPI
import io.github.ollama4j.utils.Options
import spray.json.*

import scala.concurrent.ExecutionContext
import scala.concurrent.Future
import logger.AppLogger

object Ollama {
  // init logger
  AppLogger.init()
  val LOGGER = AppLogger.logger
  private val ollamaAPI = {
    val api = new OllamaAPI(ollamaHost)
    api.setRequestTimeoutSeconds(ollamaRequestTimeoutSeconds)
    api
  }

  def handleQuery(query: String)(implicit
      system: ActorSystem,
      ec: ExecutionContext
  ): Future[HttpResponse] = {
    val ollamaOptions = new Options(new java.util.HashMap[String, Object]())
    Future {
      val result = ollamaAPI.generate(
        ollamaModel,
        s"Assume you're having a conversation. Respond to >>> $query >>> in under 100 words.",
        false,
        ollamaOptions
      )

      LOGGER.info(s"Ollama :: Processing server message: ${result.getResponse}")
      val responseText = result.getResponse
      HttpResponse(StatusCodes.OK, entity = responseText)
    }.recover { case ex: Exception =>
      LOGGER.error(s"Ollama :: Error processing query: ${ex.getMessage}")
      HttpResponse(
        StatusCodes.InternalServerError,
        entity = s"Ollama :: Error processing query: ${ex.getMessage}"
      )
    }
  }
}
