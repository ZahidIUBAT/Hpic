package cc.hotpic.browser

import java.util.Locale

/**
 * A handful of timings, so "it feels slow" can be argued with numbers.
 *
 * The values are shown in Menu → Diagnostics; each is the last measurement of that kind
 * and the count of how often it ran, which is enough to tell an HTTP read from a WebView
 * navigation without a profiler.
 */
object Perf {

    private class Sample(val millis: Long, val count: Int)

    private val samples = LinkedHashMap<String, Sample>()

    fun record(name: String, millis: Long) {
        synchronized(samples) {
            val previous = samples[name]
            val count = (previous?.count ?: 0) + 1
            // Keep a moving average so one slow first request does not define the number.
            val average = if (previous == null) {
                millis
            } else {
                ((previous.millis * previous.count) + millis) / (previous.count + 1)
            }
            samples[name] = Sample(average, count)
        }
    }

    fun summary(): String {
        val copy = synchronized(samples) { LinkedHashMap(samples) }
        if (copy.isEmpty()) return "nothing measured yet\n"
        val out = StringBuilder()
        for ((name, sample) in copy) {
            out.append(name)
                .append(": ")
                .append(String.format(Locale.US, "%d ms", sample.millis))
                .append(" (x")
                .append(sample.count)
                .append(")\n")
        }
        return out.toString()
    }
}
