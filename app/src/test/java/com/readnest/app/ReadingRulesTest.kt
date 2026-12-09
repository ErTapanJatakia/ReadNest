package com.readnest.app
import org.junit.Assert.*
import org.junit.Test
class ReadingRulesTest {
 @Test fun validPageProgress(){assertTrue(ReadingRules.isValidProgress(300,120));assertTrue(ReadingRules.isValidProgress(0,900));assertTrue(ReadingRules.isValidProgress(20,20))}
 @Test fun invalidPageProgress(){assertFalse(ReadingRules.isValidProgress(-1,0));assertFalse(ReadingRules.isValidProgress(20,-1));assertFalse(ReadingRules.isValidProgress(20,21))}
 @Test fun completionIsAutomatic(){assertEquals("COMPLETED",ReadingRules.effectiveStatus(100,100,"READING"));assertEquals("READING",ReadingRules.effectiveStatus(100,99,"READING"))}
 @Test fun goalProgressIsBounded(){assertEquals(50,ReadingRules.goalPercent(5,10));assertEquals(100,ReadingRules.goalPercent(12,10));assertEquals(0,ReadingRules.goalPercent(2,0));assertEquals(0,ReadingRules.goalPercent(-4,10))}
 @Test fun goalProgressDoesNotOverflowForLargeCounts(){assertEquals(100,ReadingRules.goalPercent(Int.MAX_VALUE,Int.MAX_VALUE/2))}
 @Test fun calendarYearBoundsAreAdjacentAndOrdered(){val bounds=ReadingRules.yearBounds(2026);assertEquals(2,bounds.size);assertTrue(bounds[0]<bounds[1]);val start=java.util.Calendar.getInstance().apply{timeInMillis=bounds[0]};assertEquals(2026,start.get(java.util.Calendar.YEAR));assertEquals(java.util.Calendar.JANUARY,start.get(java.util.Calendar.MONTH));assertEquals(1,start.get(java.util.Calendar.DAY_OF_MONTH));val end=java.util.Calendar.getInstance().apply{timeInMillis=bounds[1]};assertEquals(2027,end.get(java.util.Calendar.YEAR));assertEquals(java.util.Calendar.JANUARY,end.get(java.util.Calendar.MONTH));assertEquals(1,end.get(java.util.Calendar.DAY_OF_MONTH))}
}