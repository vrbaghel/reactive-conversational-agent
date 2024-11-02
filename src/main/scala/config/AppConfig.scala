package config

import com.typesafe.config.ConfigFactory

object AppConfig {
  private val config = ConfigFactory.load()
  // ollama config
  val ollamaHost = config.getString("ollama.host")
  val ollamaModel = config.getString("ollama.model")
  val ollamaRequestTimeoutSeconds = config.getInt("ollama.request-timeout-seconds")

  // http-server config
  val httpServerHost = config.getString("http-server.host")
  val httpServerPort = config.getInt("http-server.port")
  val httpServerRequestTimeoutSeconds = config.getInt("http-server.request-timeout-seconds")

  // grpc-server config
  val grpcServerHost = config.getString("grpc-server.host")
  val grpcServerPort = config.getInt("grpc-server.port")

  // conversation-agent config
  val conversationAgentMaxIterations = config.getInt("conversation.length") - 2
  val conversationHistoryFilePath = config.getString("conversation.file-path") // conversation history FilePath
}
