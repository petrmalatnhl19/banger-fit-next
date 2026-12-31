fun main() {
    val counts = mutableMapOf<Decision, Int>()
    for (s in Storage.values()) for (k in Keys.values())
        for (j in Phase.values()) for (a in Phase.values())
            for (i in Identity.values()) for (p in Policy.values()) {
                val d = classify(Snapshot(s,k,j,a,i,p))
                counts[d] = (counts[d] ?: 0) + 1
                if (j != a || i != Identity.MATCH || p == Policy.UNKNOWN || j == Phase.UNKNOWN) check(d == Decision.HOLD)
            }
    check(counts == mapOf(Decision.HOLD to 8810, Decision.FRESH_ELIGIBLE to 1, Decision.EXISTING_CANDIDATE to 2, Decision.REVIEW_REQUIRED to 1, Decision.POST_SWITCH_REVIEW to 5, Decision.RESTORED_CANDIDATE to 1))
    check(classify(null) == Decision.HOLD)
    println("PASS: 8820 classifier combinations and null")
}
