// To run this project, use: scala-cli run .
// (Running 'scala-cli run main.scala' will fail because it ignores project.scala dependencies)

// Warn when non-Unit expression results are unused
// Turn warnings into errors for specific issues

@main def hackerNews() =
  val fetchTop = HNFetch.getMaxItemSync()
  fetchTop.foreach(i => println(i));

