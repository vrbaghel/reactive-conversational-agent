package com.server

import akka.actor.ActorSystem
import akka.http.scaladsl.model.HttpResponse
import akka.http.scaladsl.server.Directives.*
import akka.http.scaladsl.server.Route
import akka.stream.Materializer
import akka.util.Timeout
import com.conversation.agent.ConversationAgent
import com.services.LLM
import config.AppConfig.httpServerRequestTimeoutSeconds

import scala.concurrent.ExecutionContext
import scala.concurrent.duration.DurationInt
import config.AppConfig.conversationAgentMaxIterations

object Routes {
  // Define routes
  def routes(implicit
      system: ActorSystem,
      materializer: Materializer,
      executionContext: ExecutionContext
  ): Route = {
    pathPrefix("api") {
      path("query") {
        withRequestTimeout(httpServerRequestTimeoutSeconds.seconds) {
          post {
            entity(as[String]) { query =>
              // Start automated conversation after receiving the first query
              val conversationFuture = ConversationAgent
                .startAutomatedConversation(query, conversationAgentMaxIterations)

              // Respond to the client
              onComplete(conversationFuture) {
                case scala.util.Success(response) =>
                  complete(s"Conversation Saved")
                case scala.util.Failure(ex) =>
                  complete(s"Error processing request: ${ex.getMessage}")
              }
            }
          }
        }
      }
    }
  }
}
