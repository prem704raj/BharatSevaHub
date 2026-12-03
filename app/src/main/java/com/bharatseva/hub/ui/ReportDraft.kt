package com.bharatseva.hub.ui

import com.bharatseva.hub.data.CatalogEntity

data class ReportLabels(
    val title: String, val fallbackTitle: String, val subject: String,
    val service: String, val publisher: String, val sourceChecked: String, val issueObserved: String
)

data class ReportDraft(val subject: String, val body: String)

fun makeReportDraft(item: CatalogEntity, labels: ReportLabels): ReportDraft = ReportDraft(
    subject = "${labels.subject}: ${item.name} [${item.id}]",
    body = "${labels.service}: ${item.name}\nURL: ${item.url}\n${labels.publisher}: ${item.officialOwner}\n" +
        "${labels.sourceChecked}: ${item.lastVerified}\n${labels.issueObserved}:\n"
)
