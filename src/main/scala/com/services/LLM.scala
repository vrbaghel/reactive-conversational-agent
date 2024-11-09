package com.services

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model.*
import akka.http.scaladsl.model.HttpResponse
import akka.http.scaladsl.model.StatusCodes
import akka.util.ByteString
import com.agent.service.llm_service.TextGenerationRequest
import com.agent.service.llm_service.TextGenerationResponse
import com.grpc.GrpcClient
import spray.json.*

import scala.concurrent.ExecutionContext
import scala.concurrent.Future
import logger.AppLogger

// Spray JSON protocol for parsing responses
object LLMJsonProtocol extends DefaultJsonProtocol {
  implicit val apiGatewayResponseFormat: RootJsonFormat[ApiGatewayResponse] =
    jsonFormat2(ApiGatewayResponse)
  implicit val apiGatewayBodyFormat: RootJsonFormat[ApiGatewayBody] =
    jsonFormat2(ApiGatewayBody)
}

case class ApiGatewayResponse(statusCode: Int, body: String)
case class ApiGatewayBody(response: String, model: String)

object LLM {
  // init logger
  AppLogger.init()
  val LOGGER = AppLogger.logger
  import LLMJsonProtocol._
  // Handles query processing by delegating to the gRPC service
  def handleQuery(query: String)(implicit
      system: ActorSystem,
      ec: ExecutionContext
  ): Future[HttpResponse] = {
    // Build the gRPC request
    val request = TextGenerationRequest(query)

    // Invoke the gRPC service
    GrpcClient.client
      .generateText(request)
      .map { (grpcResponse: TextGenerationResponse) =>
        val apiGatewayRaw =
          grpcResponse.generation.parseJson.convertTo[ApiGatewayResponse]
        val apiGatewayBody =
          apiGatewayRaw.body.parseJson.convertTo[ApiGatewayBody]
        LOGGER.info(s"LLM :: Processing server message: ${apiGatewayBody.response}")
        HttpResponse(StatusCodes.OK, entity = apiGatewayBody.response)
      }
      .recover { case ex: Exception =>
        LOGGER.error(s"LLM :: Error processing query: ${ex.getMessage}")
        HttpResponse(
          StatusCodes.InternalServerError,
          entity = s"LLM :: Error processing query: ${ex.getMessage}"
        )
      }
  }
}
