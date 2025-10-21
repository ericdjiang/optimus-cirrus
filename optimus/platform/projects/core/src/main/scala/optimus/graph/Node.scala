  private def getInternalImpl(isJob: Boolean): T = {
    // Note that a NullPointerException in this method generally means that the optimus runtime wasn't initialized
    // before running optimus code. For example a test class might not extend an optimus test framework, or a closure
    // might be running in a non-optimus thread.
    val ec = OGSchedulerContext.current()
    // we're assuming that unattached nodes are not shared between threads, so this should not be racy in normal usage
    if (scenarioStack() == null) attach(ec.scenarioStack)
    if (isJob) Edges.ensureJobNodeTracked(this)
    ec.runAndWait(this)
    ec.getCurrentNodeTask.combineInfo(this, ec)
    result
  }

  protected def getInternal: T = getInternalImpl(false)

  /*
   * [JOB_EXPERIMENTAL] This is the variant for @job-annotated nodes, it also publishes edge crumbs to track the dependency graph.
   * [PLUGIN_ENTRY] Used by rawNodes Blocking get - evaluates this node, returning result when done (or throwing any
   * evaluation exception). Note: we are about to remove the last exemption
   */
  final def getJob: T = getInternalJob

  protected def getInternalJob: T = getInternalImpl(true)