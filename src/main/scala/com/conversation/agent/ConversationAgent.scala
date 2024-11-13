package com.conversation.agent

import java.util.UUID
import java.time.Instant
import akka.actor.ActorSystem
import akka.http.scaladsl.model.*

import scala.concurrent.{ExecutionContext, Future}
import java.io.*
import scala.util.{Failure, Success}
import akka.http.scaladsl.Http
import spray.json.*
import akka.util.ByteString
import akka.stream.Materializer
import com.grpc.GrpcClient
import com.services.{LLM, Ollama}
import logger.AppLogger
import config.AppConfig.conversationHistoryFilePath

// Case classes for metadata and conversation messages
case class ConversationMetadata(timestamp: String, initiator: String)
case class ConversationMessage(metadata: ConversationMetadata, message: String)

// Conversation agent to handle automated conversation
object ConversationAgent {
  // init logger
  AppLogger.init()
  val LOGGER = AppLogger.logger
  // Method to start conversation and save messages
  def startAutomatedConversation(initialPrompt: String, maxIterations: Int)(implicit system: ActorSystem, ec: ExecutionContext): Future[HttpResponse] = {
    val sessionId = UUID.randomUUID().toString
    var conversationHistory = List[ConversationMessage]()
    var currentPrompt = initialPrompt

//    record first message
    val timestamp = Instant.now().toString
    val clientMessage = ConversationMessage(
      ConversationMetadata(timestamp, "client"),
      currentPrompt
    )
    conversationHistory = conversationHistory :+ clientMessage

    // Start conversation with automated message exchanges
    val conversationFuture = (1 to maxIterations).foldLeft(Future.successful(HttpResponse(StatusCodes.OK))) { (prevFuture, i) =>
      prevFuture.flatMap { _ =>
        LOGGER.info(s"Conversation iteration $i")
        val timestamp = Instant.now().toString
        val initiator = if (i % 2 == 1) "client" else "server" // Alternating initiators

        if (initiator == "client") {
          // Process client message
          LOGGER.info(s"Processing client message: $currentPrompt")
          currentPrompt = s"Assume you're having a conversation. Respond to >>> $currentPrompt >>> in under 100 words."
          // Process LLM response and chain to Ollama
          LLM.handleQuery(currentPrompt).flatMap { llmServerResponse =>
            llmServerResponse.entity.dataBytes.runFold(ByteString.empty)(_ ++ _).flatMap { body =>
              val serverText = body.utf8String

              val serverMessage = ConversationMessage(
                ConversationMetadata(Instant.now().toString, "server"),
                serverText.replaceAll("\n", "").trim
              )
              conversationHistory = conversationHistory :+ serverMessage

              LOGGER.info(s"Processing server message: $serverText")
              currentPrompt = serverText
              Ollama.handleQuery(currentPrompt).flatMap { ollamaServerResponse =>
                ollamaServerResponse.entity.dataBytes.runFold(ByteString.empty)(_ ++ _).map { ollamaBody =>
                  val ollamaText = ollamaBody.utf8String

                  val clientMessage = ConversationMessage(
                    ConversationMetadata(Instant.now().toString, "client"),
                    ollamaText.replaceAll("\n", "").trim
                  )
                  conversationHistory = conversationHistory :+ clientMessage
                  currentPrompt = clientMessage.message

                  // Return HttpResponse
                  HttpResponse(StatusCodes.OK, entity = ollamaText)
                }
              }
            }
          }
        } else {
          Future.successful(HttpResponse(StatusCodes.InternalServerError, entity = "Unexpected initiator"))
        }
      }
    }
    // Save conversation history to file after completion
    conversationFuture.onComplete {
      case Success(_) => saveConversationHistory(sessionId, conversationHistory)
      case Failure(ex) => LOGGER.error(s"Conversation failed: ${ex.getMessage}")
    }
    conversationFuture
  }

  // Save conversation to file (YAML or text)
  def saveConversationHistory(conversationId: String, conversationHistory: List[ConversationMessage]): Unit = {
    val historyFile = new File(conversationHistoryFilePath)
    val historyData = conversationHistory.map { msg =>
      s"""
         |initiator: ${msg.metadata.initiator}
         |message: ${msg.message.replace("\n", "").trim()}
         """.stripMargin
    }.mkString("\n---\n")

    // Write to YAML or text file
    val writer = new PrintWriter(historyFile)
    writer.write(s"conversationId: $conversationId \n\n")
    writer.write(historyData)
    writer.close()
    LOGGER.info(s"Conversation saved to $conversationHistoryFilePath")
  }
}
