package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.string
import si.whitesmoke.obd.i18n.stringResource

/** Navedba virov (odločitev lastnika 27. 12. 2026, FS-VSE-05): CC BY-SA 4.0 zahteva vir, licenco in opis sprememb, MIT svoje besedilo. */
object DataSources {
    const val OBDB = "https://github.com/OBDb"
    const val CC_BY_SA = "https://creativecommons.org/licenses/by-sa/4.0/"
    const val MIT = "Fault code descriptions: dtc-database (github.com/Wal33D/dtc-database), MIT License, Copyright (c) 2024 Waleed Judah; additional VW group descriptions: vibesODB2 (github.com/orviwan/vibesODB2), MIT License, Copyright (c) 2026 vibesODB2 Contributors\n\n" +
        "Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the \"Software\"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:\n\n" +
        "The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.\n\n" +
        "THE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE."
}

/** Vir in licenca podatkov OBDb s povezavama. */
@Composable
fun ObdbCredit(app: AppServices) {
    fun open(url: String) { if (!app.platform.openUrl(url)) app.platform.toast(string(R.string.dtc_no_browser)) }
    Column {
        Text(stringResource(R.string.raw_credit), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = { open(DataSources.OBDB) }) { Text("github.com/OBDb") }
        TextButton(onClick = { open(DataSources.CC_BY_SA) }) { Text("CC BY-SA 4.0") }
    }
}
