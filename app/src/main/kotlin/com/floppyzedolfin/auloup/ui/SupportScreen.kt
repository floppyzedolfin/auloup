package com.floppyzedolfin.auloup.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.floppyzedolfin.auloup.R

/**
 * Au loup! is not for profit and asks nothing for itself; this screen points to
 * French wildlife associations so a user who wants to give back funds the welfare
 * of *real* wolves instead. Each card opens the association's online-donation page.
 */
@Composable
internal fun SupportScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    AuLoupScaffold(
        title = { Text(stringResource(R.string.support)) },
        onBack = onBack,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                introWithCapLoupLink(
                    intro = stringResource(R.string.support_intro),
                    linkColor = MaterialTheme.colorScheme.primary,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            SupportOrgs.forEach { org ->
                OrgCard(org = org, onDonate = { openUrl(context, org.donateUrl) })
            }
            Text(
                stringResource(R.string.support_tax),
                // Full-contrast onSurface (not the dim onSurfaceVariant) at body
                // size: this note sits over the busy Iris backdrop, where a faint
                // grey footnote is hard to read.
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** The collective whose member associations this screen lists; linked from the intro. */
private const val CAP_LOUP = "CAP Loup"
private const val CAP_LOUP_URL = "https://www.cap-loup.fr/"

/**
 * The intro with the (proper-noun, untranslated) "CAP Loup" mention turned into a
 * link to the collective's site. The substring is identical across every locale,
 * so we linkify it in place rather than splitting the sentence in each translation;
 * if a translation somehow drops it, the text is appended unchanged.
 */
@Composable
private fun introWithCapLoupLink(intro: String, linkColor: Color): AnnotatedString =
    remember(intro, linkColor) {
        val idx = intro.indexOf(CAP_LOUP)
        buildAnnotatedString {
            if (idx < 0) {
                append(intro)
                return@buildAnnotatedString
            }
            append(intro, 0, idx)
            withLink(
                LinkAnnotation.Url(
                    CAP_LOUP_URL,
                    TextLinkStyles(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)),
                ),
            ) {
                append(CAP_LOUP)
            }
            append(intro, idx + CAP_LOUP.length, intro.length)
        }
    }

@Composable
private fun OrgCard(org: SupportOrg, onDonate: () -> Unit) {
    ElevatedCard(onClick = onDonate, modifier = Modifier.fillMaxWidth()) {
        Column(
            // fillMaxWidth so the End-aligned donate button lands at the card edge
            // regardless of how wide the description wraps; otherwise short
            // descriptions leave the button floating mid-card and the buttons
            // don't line up between cards.
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(org.name, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(org.descriptionRes),
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(
                onClick = onDonate,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(stringResource(R.string.support_donate))
                Icon(
                    painter = painterResource(R.drawable.ic_open_in_new),
                    contentDescription = null,
                )
            }
        }
    }
}

/** A wildlife association the user can donate to. The name is a proper noun (untranslated). */
private data class SupportOrg(val name: String, @StringRes val descriptionRes: Int, val donateUrl: String)

/** Founding members of the CAP Loup collective; see README "Soutenir les loups". */
private val SupportOrgs = listOf(
    SupportOrg(
        name = "ASPAS",
        descriptionRes = R.string.support_org_aspas_desc,
        donateUrl = "https://www.aspas-nature.org/nous-soutenir/faire-un-don/",
    ),
    SupportOrg(
        name = "FERUS",
        descriptionRes = R.string.support_org_ferus_desc,
        donateUrl = "https://www.ferus.fr/soutenez-nos-actions/dons-2",
    ),
    SupportOrg(
        name = "WWF France",
        descriptionRes = R.string.support_org_wwf_desc,
        donateUrl = "https://faireundon.wwf.fr/",
    ),
)

/** Opens [url] in the user's browser; no-op if no browser can handle it. */
private fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
}
