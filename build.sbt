name := "cs441_hw3"

version := "1.0"

scalaVersion := s"3.3.4"

resolvers += "Akka library repository".at("https://repo.akka.io/maven")

val akkaVersion = "2.10.0"

// Run in a separate JVM, to make sure sbt waits until all threads have
// finished before returning.
// If you want to keep the application running while executing other
// sbt tasks, consider https://github.com/spray/sbt-revolver/
enablePlugins(AssemblyPlugin, ProtocPlugin)

// Set up merge strategy to avoid duplicate conflicts
assemblyMergeStrategy in assembly := {
  case PathList("META-INF", "services", xs @ _*) => MergeStrategy.concat
  case PathList("META-INF", xs @ _*)             => MergeStrategy.discard
  case PathList("module-info.class")             => MergeStrategy.discard
  case PathList("META-INF", "native-image", xs @ _*) => MergeStrategy.discard
  case PathList("google", "protobuf", xs @ _*)   => MergeStrategy.first
  case x =>
    val oldStrategy = (assemblyMergeStrategy in assembly).value
    oldStrategy(x)
}

assembly / mainClass := Some("Main")  // Set the main class

libraryDependencies ++= Seq(
//  akka
  "com.typesafe.akka" %% "akka-actor-typed" % akkaVersion,
  "com.typesafe.akka" %% "akka-stream" % akkaVersion,
  "com.typesafe.akka" %% "akka-http" % "10.7.0",
  "com.typesafe.akka" %% "akka-actor-testkit-typed" % akkaVersion % Test,

//  grpc
  "io.grpc" % "grpc-netty" % "1.68.1",
  "io.grpc" % "grpc-protobuf" % "1.68.1",
  "io.grpc" % "grpc-stub" % "1.68.1",
  "com.thesamet.scalapb" %% "scalapb-runtime" % "0.11.14" % "protobuf", // ScalaPB runtime
  "com.thesamet.scalapb" %% "scalapb-runtime-grpc" % "0.11.17",          // ScalaPB gRPC runtime

  "io.github.ollama4j" % "ollama4j" % "1.0.89",
  "ch.qos.logback" % "logback-classic" % "1.5.6",
  "com.typesafe" % "config" % "1.4.3",
  "org.scalatest" %% "scalatest" % "3.2.18" % Test,
  "io.spray" %% "spray-json" % "1.3.6"
)

// Protobuf and ScalaPB settings
Compile / PB.protoSources := Seq(sourceDirectory.value / "main" / "proto")
Compile / PB.targets := Seq(
  scalapb.gen(grpc = true) -> (Compile / sourceManaged).value
)
