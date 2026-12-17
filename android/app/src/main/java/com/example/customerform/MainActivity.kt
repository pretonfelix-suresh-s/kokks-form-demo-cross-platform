package com.example.customerform

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.util.Calendar

private val Blue = Color(0xFF3157D5)
private val Ink = Color(0xFF192338)
private val Muted = Color(0xFF667085)
private val Page = Color(0xFFF4F6FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CustomerFormApp() }
    }
}

private enum class Kind { TEXT, NUMBER, DATE, TIME, SELECT, RADIO, CHECKBOX, TEXTAREA }
private data class FieldDef(
    val label: String,
    val kind: Kind,
    val required: Boolean = false,
    val options: List<String> = emptyList(),
    val fullWidth: Boolean = false
)
private data class FormOption(val label: String, val title: String, val fields: List<FieldDef>)
private data class FormType(val label: String, val options: Map<String, FormOption>)

private fun f(label: String, kind: Kind, required: Boolean = false, options: List<String> = emptyList(), full: Boolean = false) =
    FieldDef(label, kind, required, options, full)

private val schema = linkedMapOf(
    "business" to FormType("Business Development", linkedMapOf(
        "new" to FormOption("New Business Opportunity", "New business opportunity", listOf(
            f("Opportunity / project name", Kind.TEXT, true), f("Estimated business value", Kind.NUMBER),
            f("Expected closing date", Kind.DATE), f("Budget range", Kind.SELECT, options = listOf("Below ₹1 lakh", "₹1–5 lakh", "₹5–20 lakh", "Above ₹20 lakh")),
            f("Decision maker", Kind.TEXT), f("Opportunity description", Kind.TEXTAREA, full = true)
        )),
        "loan" to FormOption("Loan / Financial Proposal", "Loan and financial proposal", listOf(
            f("Loan type", Kind.SELECT, true, listOf("Business loan", "Equipment loan", "Working capital", "Other")),
            f("Requested loan amount", Kind.NUMBER, true), f("Preferred term (months)", Kind.NUMBER),
            f("Annual business income", Kind.NUMBER), f("Collateral available?", Kind.RADIO, options = listOf("Yes", "No")),
            f("Additional financial details", Kind.TEXTAREA, full = true)
        )),
        "partner" to FormOption("Partnership Proposal", "Partnership proposal", listOf(
            f("Partnership type", Kind.SELECT, options = listOf("Channel partner", "Technology partner", "Reseller", "Strategic alliance")),
            f("Partner organization", Kind.TEXT, true), f("Proposed start date", Kind.DATE), f("Target territory", Kind.TEXT),
            f("Partnership objectives", Kind.TEXTAREA, full = true)
        ))
    )),
    "renewal" to FormType("Renewal", linkedMapOf(
        "contract" to FormOption("Contract Renewal", "Contract renewal details", listOf(
            f("Contract number", Kind.TEXT, true), f("Renewal from date", Kind.DATE, true), f("Renewal till date", Kind.DATE, true),
            f("Renewal term", Kind.SELECT, options = listOf("6 months", "1 year", "2 years", "3 years")),
            f("Renewal value", Kind.NUMBER), f("Renewal notes", Kind.TEXTAREA, full = true)
        )),
        "subscription" to FormOption("Subscription Renewal", "Subscription renewal details", listOf(
            f("Subscription ID", Kind.TEXT, true), f("Current plan", Kind.SELECT, options = listOf("Basic", "Standard", "Premium", "Enterprise")),
            f("Current period from", Kind.DATE), f("Current period till", Kind.DATE, true),
            f("Enable auto-renewal?", Kind.RADIO, options = listOf("Yes", "No")), f("Subscription notes", Kind.TEXTAREA, full = true)
        )),
        "warranty" to FormOption("Warranty Extension", "Warranty extension details", listOf(
            f("Product / model", Kind.TEXT, true), f("Serial number", Kind.TEXT), f("Current warranty expiry", Kind.DATE, true),
            f("Extension period", Kind.SELECT, options = listOf("3 months", "6 months", "1 year", "2 years")),
            f("Warranty notes", Kind.TEXTAREA, full = true)
        ))
    )),
    "maintenance" to FormType("Maintenance", linkedMapOf(
        "preventive" to FormOption("Preventive Maintenance", "Preventive maintenance details", listOf(
            f("Asset / equipment name", Kind.TEXT, true), f("Asset ID", Kind.TEXT), f("Scheduled maintenance date", Kind.DATE, true),
            f("Preferred time", Kind.TIME), f("Maintenance frequency", Kind.SELECT, options = listOf("Monthly", "Quarterly", "Half-yearly", "Annually")),
            f("Maintenance checklist / notes", Kind.TEXTAREA, full = true)
        )),
        "repair" to FormOption("Repair Request", "Repair request details", listOf(
            f("Equipment / product", Kind.TEXT, true), f("Issue category", Kind.SELECT, options = listOf("Electrical", "Mechanical", "Software", "Other")),
            f("Priority", Kind.RADIO, options = listOf("Low", "Medium", "High", "Critical")), f("Issue noticed on", Kind.DATE),
            f("Equipment stopped?", Kind.RADIO, options = listOf("Yes", "No")), f("Describe the issue", Kind.TEXTAREA, true, full = true)
        )),
        "inspection" to FormOption("Site Inspection", "Site inspection details", listOf(
            f("Inspection site address", Kind.TEXT, true), f("Inspection date", Kind.DATE, true), f("Assigned inspector", Kind.TEXT),
            f("Inspection type", Kind.SELECT, options = listOf("Routine", "Safety", "Quality", "Compliance")),
            f("Special access required?", Kind.CHECKBOX), f("Inspection instructions", Kind.TEXTAREA, full = true)
        ))
    )),
    "support" to FormType("Customer Support", linkedMapOf(
        "complaint" to FormOption("Complaint", "Complaint details", listOf(
            f("Complaint category", Kind.SELECT, options = listOf("Product", "Service", "Billing", "Delivery", "Other")),
            f("Date of complaint", Kind.DATE, true), f("Severity", Kind.RADIO, options = listOf("Low", "Medium", "High")),
            f("Complaint description", Kind.TEXTAREA, true, full = true)
        )),
        "enquiry" to FormOption("General Enquiry", "General enquiry details", listOf(
            f("Enquiry topic", Kind.SELECT, options = listOf("Product information", "Pricing", "Order status", "Other")),
            f("Preferred response method", Kind.SELECT, options = listOf("Email", "Phone", "SMS")), f("Response required by", Kind.DATE),
            f("What would the customer like to know?", Kind.TEXTAREA, true, full = true)
        )),
        "feedback" to FormOption("Feedback", "Customer feedback details", listOf(
            f("Feedback area", Kind.SELECT, options = listOf("Product", "Service", "Staff", "Overall experience")),
            f("Rating (1–5)", Kind.NUMBER), f("Feedback date", Kind.DATE),
            f("Would customer recommend us?", Kind.RADIO, options = listOf("Yes", "No", "Not sure")),
            f("Feedback comments", Kind.TEXTAREA, true, full = true)
        ))
    ))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerFormApp() {
    var opened by remember { mutableStateOf(false) }
    var customerName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedTypeKey by remember { mutableStateOf("") }
    var selectedOptionKey by remember { mutableStateOf("") }
    val values = remember { mutableStateMapOf<String, String>() }
    var errors by remember { mutableStateOf(setOf<String>()) }
    var submittedJson by remember { mutableStateOf("") }
    val type = schema[selectedTypeKey]
    val option = type?.options?.get(selectedOptionKey)

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Page)) {
        Column(
            Modifier.fillMaxSize().background(Page).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text("CUSTOMER OPERATIONS", color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Kokk's Form Demo", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Create a customer form, choose one of four form types, then choose a related option. The fields change based on both selections.", color = Muted, lineHeight = 21.sp)
            }
            if (!opened) {
                CardBlock {
                    Text("Create a form", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("Tap the button to open the form fields.", color = Muted)
                    Button(onClick = { opened = true }, modifier = Modifier.fillMaxWidth()) { Text("＋  Create Form") }
                }
            } else {
                CardBlock {
                    SectionHeading("1. Customer details", "These fields are common to every form type.")
                    ResponsiveField { TextEntry("Customer name", customerName, { customerName = it }, true, "Enter customer name", errors.contains("Customer name")) }
                    ResponsiveField { TextEntry("Customer location", location, { location = it }, true, "City, region or address", errors.contains("Customer location")) }
                    ResponsiveField { TextEntry("Customer email", email, { email = it }, hint = "name@example.com", isEmail = true, error = errors.contains("Customer email")) }
                    ResponsiveField { TextEntry("Customer phone", phone, { phone = it }, hint = "Phone number") }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Color(0xFFE7EAF0))
                    SectionHeading("2. Select form type", "The second dropdown options depend on the form type you select.")
                    DropdownField("Form type", schema.mapValues { it.value.label }, selectedTypeKey, errors.contains("Form type")) { key ->
                        selectedTypeKey = key; selectedOptionKey = ""; values.clear(); errors = emptySet(); submittedJson = ""
                    }
                    if (type != null) {
                        Spacer(Modifier.height(10.dp))
                        DropdownField("${type.label} option", type.options.mapValues { it.value.label }, selectedOptionKey, errors.contains("Specific option")) { key ->
                            selectedOptionKey = key; values.clear(); errors = emptySet(); submittedJson = ""
                        }
                    }
                    if (option != null) {
                        HorizontalDivider(Modifier.padding(vertical = 18.dp), color = Color(0xFFE7EAF0))
                        Text(option.title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(10.dp))
                        option.fields.forEach { field ->
                            DynamicField(field, values[field.label].orEmpty(), { values[field.label] = it }, errors.contains(field.label))
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = {
                            customerName = ""; location = ""; email = ""; phone = ""; selectedTypeKey = ""; selectedOptionKey = ""
                            values.clear(); errors = emptySet(); submittedJson = ""
                        }, modifier = Modifier.weight(1f)) { Text("Clear") }
                        Button(onClick = {
                            val missing = mutableSetOf<String>()
                            if (customerName.isBlank()) missing += "Customer name"
                            if (location.isBlank()) missing += "Customer location"
                            if (email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) missing += "Customer email"
                            if (selectedTypeKey.isBlank()) missing += "Form type"
                            if (type != null && selectedOptionKey.isBlank()) missing += "Specific option"
                            option?.fields?.filter { it.required }?.forEach { field -> if (values[field.label].isNullOrBlank()) missing += field.label }
                            errors = missing
                            if (missing.isEmpty() && type != null && option != null) {
                                val json = JSONObject()
                                json.put("Customer name", customerName); json.put("Customer location", location)
                                if (email.isNotBlank()) json.put("Customer email", email)
                                if (phone.isNotBlank()) json.put("Customer phone", phone)
                                json.put("Form type", type.label); json.put("Specific option", option.label)
                                option.fields.forEach { field ->
                                    val value = values[field.label].orEmpty()
                                    if (value.isNotBlank()) json.put(field.label, value)
                                    else if (field.kind == Kind.CHECKBOX) json.put(field.label, "false")
                                }
                                submittedJson = json.toString(2)
                            }
                        }, modifier = Modifier.weight(1f)) { Text("Submit Form") }
                    }
                    if (errors.isNotEmpty()) {
                        Text("Please complete the required fields and check any invalid entries.", color = Color(0xFFB42318), fontSize = 13.sp)
                    }
                    if (submittedJson.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEFFAF3))) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Submission received (demo)", fontWeight = FontWeight.Bold, color = Ink)
                                Text("Collected form values:", color = Muted, fontSize = 13.sp)
                                Text(submittedJson, color = Ink, fontSize = 12.sp, lineHeight = 17.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
    Text(subtitle, color = Muted, fontSize = 13.sp)
}

@Composable
private fun ResponsiveField(content: @Composable () -> Unit) { content() }

@Composable
private fun TextEntry(label: String, value: String, onValue: (String) -> Unit, required: Boolean = false, hint: String = "", isEmail: Boolean = false, error: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        FieldLabel(label, required)
        OutlinedTextField(value, onValue, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text(hint) },
            isError = error, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = if (isEmail) androidx.compose.ui.text.input.KeyboardType.Email else androidx.compose.ui.text.input.KeyboardType.Text))
        if (error) Text(if (isEmail) "Enter a valid email address." else "This field is required.", color = Color(0xFFB42318), fontSize = 12.sp)
    }
}

@Composable
private fun FieldLabel(label: String, required: Boolean = false) {
    Text(label + if (required) " *" else "", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Ink)
}

@Composable
private fun DropdownField(label: String, options: Map<String, String>, selected: String, error: Boolean = false, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        FieldLabel(label, true)
        Box {
            OutlinedTextField(value = options[selected].orEmpty(), onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth().clickable { expanded = true },
                placeholder = { Text("-- Choose an option --") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, isError = error)
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.88f).background(Color.White)) {
                options.forEach { (key, text) -> DropdownMenuItem(text = { Text(text) }, onClick = { onSelect(key); expanded = false }) }
            }
        }
    }
}

@Composable
private fun DynamicField(field: FieldDef, value: String, onValue: (String) -> Unit, error: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        FieldLabel(field.label, field.required)
        when (field.kind) {
            Kind.TEXT, Kind.NUMBER, Kind.TEXTAREA -> OutlinedTextField(
                value = value, onValueChange = onValue, modifier = Modifier.fillMaxWidth(),
                singleLine = field.kind != Kind.TEXTAREA, minLines = if (field.kind == Kind.TEXTAREA) 3 else 1,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = if (field.kind == Kind.NUMBER) androidx.compose.ui.text.input.KeyboardType.Decimal else androidx.compose.ui.text.input.KeyboardType.Text),
                isError = error
            )
            Kind.SELECT -> DropdownField(field.label, field.options.mapIndexed { index, s -> index.toString() to s }.toMap(),
                field.options.indexOf(value).takeIf { it >= 0 }?.toString().orEmpty(), error) { key -> onValue(field.options[key.toInt()]) }
            Kind.RADIO -> Column {
                field.options.forEach { choice ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onValue(choice) }.padding(vertical = 3.dp)) {
                        RadioButton(selected = value == choice, onClick = { onValue(choice) })
                        Text(choice, color = Ink)
                    }
                }
            }
            Kind.CHECKBOX -> Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = value == "true", onCheckedChange = { onValue(it.toString()) })
                Text("Yes", color = Ink)
            }
            Kind.DATE -> DateInput(value, onValue, error)
            Kind.TIME -> TimeInput(value, onValue)
        }
        if (error) Text("This field is required.", color = Color(0xFFB42318), fontSize = 12.sp)
    }
}

@Composable
private fun DateInput(value: String, onValue: (String) -> Unit, error: Boolean) {
    val context = LocalContext.current
    OutlinedTextField(value, {}, modifier = Modifier.fillMaxWidth().clickable {
        val cal = Calendar.getInstance()
        DatePickerDialog(context, { _, year, month, day -> onValue("%04d-%02d-%02d".format(year, month + 1, day)) },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }, readOnly = true, placeholder = { Text("Select date") }, trailingIcon = { Text("▦", modifier = Modifier.padding(end = 12.dp)) }, isError = error)
}

@Composable
private fun TimeInput(value: String, onValue: (String) -> Unit) {
    val context = LocalContext.current
    OutlinedTextField(value, {}, modifier = Modifier.fillMaxWidth().clickable {
        val cal = Calendar.getInstance()
        TimePickerDialog(context, { _, hour, minute -> onValue("%02d:%02d".format(hour, minute)) },
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
    }, readOnly = true, placeholder = { Text("Select time") }, trailingIcon = { Text("◷", modifier = Modifier.padding(end = 12.dp)) })
}
