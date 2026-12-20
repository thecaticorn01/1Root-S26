package com.one.root

internal enum class JobKind {
    RUN, DEPLOY, CLEAN
}

internal class JobState private constructor(val kind: JobKind) {

    @Volatile
    var active: Boolean = true
        private set

    companion object {
        private val lock = Any()

        @Volatile
        private var current: JobState? = null

        fun tryStart(kind: JobKind): JobState? = synchronized(lock) {
            val running = current
            if (running != null && running.active) {
                null
            } else {
                JobState(kind).also { current = it }
            }
        }

        fun current(): JobState? = synchronized(lock) {
            current?.takeIf { it.active }
        }

        fun isActive(): Boolean = current() != null
    }

    fun finish() {
        synchronized(lock) {
            active = false
            if (current === this) {
                current = null
            }
        }
    }

    fun describe(): String = when (kind) {
        JobKind.RUN -> "exploit"
        JobKind.DEPLOY -> "deploy payload"
        JobKind.CLEAN -> "clean"
    }
}
