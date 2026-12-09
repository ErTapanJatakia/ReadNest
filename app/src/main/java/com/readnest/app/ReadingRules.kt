package com.readnest.app
object ReadingRules {
 val statuses=setOf("WANT","READING","COMPLETED","PAUSED")
 fun isValidProgress(totalPages:Int,currentPage:Int)=totalPages>=0&&currentPage>=0&&(totalPages==0||currentPage<=totalPages)
 fun effectiveStatus(totalPages:Int,currentPage:Int,selected:String)=if(totalPages>0&&currentPage>=totalPages)"COMPLETED" else selected
 fun goalPercent(completed:Int,target:Int):Int = if(target<=0) 0 else ((completed.coerceAtLeast(0).toLong()*100L/target.toLong()).coerceAtMost(100L)).toInt()
}