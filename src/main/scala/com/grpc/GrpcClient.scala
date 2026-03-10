package com.grpc

import com.agent.service.llm_service.LLMServiceGrpc
import config.AppConfig.grpcServerHost
import config.AppConfig.grpcServerPort
import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder

// Singleton object to manage the gRPC client and channel
object GrpcClient {
  // Create a gRPC channel and client (this is done once)
  private val channel: ManagedChannel = ManagedChannelBuilder.forAddress(grpcServerHost, grpcServerPort)
    .usePlaintext()  // Use plaintext for local communication (no encryption)
    .build()

  val client: LLMServiceGrpc.LLMServiceStub = LLMServiceGrpc.stub(channel)

  // Shutdown the channel gracefully when the application stops
  def shutdown(): Unit = {
    channel.shutdown().awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)
  }
}