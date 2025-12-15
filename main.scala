//> using scala "3.3.0"
//> using dep "com.lihaoyi::os-lib:0.11.6"
//> using dep "io.getkyo::kyo-prelude:1.0-RC1"
//> using dep "io.getkyo::kyo-core:1.0-RC1"

// Kyo recommended flags updated for Scala 3.

// Warn when non-Unit expression results are unused
//> using options -Wvalue-discard
// Enable all unused warnings (imports, locals, privates, params) - New in 3.3
//> using options -Wunused:all
// Turn warnings into errors for specific issues
//> using options -Wconf:msg=(discarded.*value|pure.*expression):error

@main def hello() =
  println("Hello from Scala CLI!")
  println(s"Current directory: ${os.pwd}")
