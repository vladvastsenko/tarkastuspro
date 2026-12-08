package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.vladi.valvontapoytakirja.data.ReportRepository

internal val proSharedPartyKeys=setOf("customer","site","address","installer","inspector")
private val addresses=mapOf(
    "en" to "Site address",
    "fi" to "Kohteen osoite",
    "ru" to "Адрес объекта",
    "et" to "Objekti aadress",
    "sv" to "Objektets adress",
    "nb" to "Byggeplassens adresse",
    "da" to "Byggepladsens adresse",
    "lv" to "Objekta adrese",
    "lt" to "Objekto adresas",
    "fr" to "Adresse du chantier",
    "es" to "Dirección de la obra",
    "it" to "Indirizzo del cantiere",
    "de" to "Objektadresse",
    "pl" to "Adres obiektu",
    "pt" to "Morada da obra",
    "cs" to "Adresa stavby",
    "ro" to "Adresa șantierului",
    "hu" to "Helyszín címe",
    "el" to "Διεύθυνση έργου",
    "sk" to "Adresa stavby",
    "bg" to "Адрес на обекта",
    "hr" to "Adresa gradilišta",
    "sl" to "Naslov gradbišča",
    "uk" to "Адреса об’єкта",
    "is" to "Heimilisfang verkstaðar"
)
internal fun proAddressLabel(language:String)=addresses[language.substringBefore('-')]?:addresses.getValue("en")
internal fun proPartyValue(d:CustomDocument,key:String):String =
    d.values["project/$key"] ?: when(key){
        "customer"->d.customerText
        "site"->d.siteText.substringBefore("\n")
        "address"->d.siteText.substringAfter("\n",d.siteText).ifBlank{d.values["project/site"].orEmpty()}
        "inspector"->d.inspectorText
        else->""
    }
internal fun proPartyEdit(d:CustomDocument,key:String,value:String):CustomDocument {
    if(proPartyValue(d,key)==value)return d
    val values=d.values+("project/$key" to value)
    return when(key){
        "customer"->d.copy(customerId="",customerText=value,siteId="",
            values=values+("project/address" to proPartyValue(d,"address")),planPages=d.planPages.filter{it.standalone})
        "address","site"->{
            val oldAddress=proPartyValue(d,"address")
            val oldSite=proPartyValue(d,"site")
            val address=if(key=="address")value else oldAddress
            // Legacy manual records stored the address in the site field. Do not retain that as an unrelated site name.
            val site=if(key=="site")value else oldSite.takeUnless{it==oldAddress}.orEmpty()
            d.copy(siteId="",siteText=listOf(site,address).filter{it.isNotBlank()}.distinct().joinToString("\n"),
                values=values+mapOf("project/site" to site.ifBlank{address},"project/address" to address),
                planPages=d.planPages.filter{it.standalone})
        }
        "inspector"->d.copy(inspectorId="",inspectorText=value,values=values-"project/certificate")
        else->d.copy(values=values)
    }
}
@Composable
internal fun ProPartiesCard(d:CustomDocument,repository:ReportRepository,language:String,enabled:Boolean,
    update:((CustomDocument)->CustomDocument)->Unit){
    val words=fireLabels(language)
    val customers=remember(repository){repository.listCustomers()}
    val sites=remember(repository,d.customerId){repository.listSites(d.customerId.takeIf{it.isNotBlank()})}
    val inspectors=remember(repository){repository.listInspectors()}
    val settings=remember(repository){repository.loadSettings()}
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.loc2_site_parties),style=MaterialTheme.typography.titleMedium,fontWeight=androidx.compose.ui.text.font.FontWeight.Bold)
            ProSavedPartyChoice(stringResource(R.string.ui_select_saved_customer),customers.firstOrNull{it.id==d.customerId}?.name.orEmpty(),
                customers.map{it.id to it.name},enabled){id->
                val c=customers.first{it.id==id}
                val details=listOf(c.name,c.businessId,c.address,listOf(c.postalCode,c.city).filter{it.isNotBlank()}.joinToString(" "),c.contactPerson,c.phone,c.email).filter{it.isNotBlank()}.joinToString("\n")
                update{old->
                    if(old.customerId==id)old.copy(customerText=details,values=old.values+("project/customer" to c.name))
                    else old.copy(customerId=id,customerText=details,siteId="",siteText="",planPages=old.planPages.filter{it.standalone},
                        values=old.values+mapOf("project/customer" to c.name,"project/site" to "","project/address" to ""))
                }
            }
            if(d.customerId.isNotBlank())ProSavedPartyChoice(stringResource(R.string.choose_site_fallback),sites.firstOrNull{it.id==d.siteId}?.name.orEmpty(),
                sites.map{it.id to listOf(it.name,it.address).filter{v->v.isNotBlank()}.joinToString(" · ")},enabled){id->
                val site=sites.first{it.id==id}
                update{old->old.copy(siteId=id,siteText=listOf(site.name,site.address).filter{it.isNotBlank()}.joinToString("\n"),
                    values=old.values+mapOf("project/site" to site.name.ifBlank{site.address},"project/address" to site.address),
                    planPages=if(old.siteId==id)old.planPages else old.planPages.filter{it.standalone})}
            }
            for(key in listOf("customer","site","address","installer")){
                OutlinedTextField(proPartyValue(d,key),{value->update{proPartyEdit(it,key,value)}},
                    label={Text(when(key){"address"->proAddressLabel(language);"site"->stringResource(R.string.settings_site_name);else->words.getValue(key)})},
                    modifier=Modifier.fillMaxWidth(),enabled=enabled)
            }
            if(inspectors.size>1)ProSavedPartyChoice(stringResource(R.string.inspector_select),inspectors.firstOrNull{it.id==d.inspectorId}?.name.orEmpty(),
                inspectors.map{it.id to it.name},enabled){id->
                val inspector=inspectors.first{it.id==id}
                val details=listOf(inspector.name,inspector.certificateNumber,inspector.phone,inspector.email).filter{it.isNotBlank()}.joinToString("\n")
                update{it.copy(inspectorId=id,inspectorText=details,values=it.values+mapOf("project/inspector" to details,"project/certificate" to inspector.certificateNumber))}
            }
            val inspector=proPartyValue(d,"inspector").ifBlank{inspectors.singleOrNull()?.name?:settings.inspectorName}
            if(inspector.isNotBlank())Text(words.getValue("inspector")+": "+inspector.substringBefore('\n'),style=MaterialTheme.typography.bodySmall)
    }
}
@Composable private fun ProSavedPartyChoice(label:String,selected:String,options:List<Pair<String,String>>,enabled:Boolean,onSelect:(String)->Unit){
    var open by remember{mutableStateOf(false)}
    Box{
        OutlinedButton(enabled=enabled&&options.isNotEmpty(),onClick={open=true},modifier=Modifier.fillMaxWidth()){
            Text(selected.ifBlank{label}+" ▾")
        }
        DropdownMenu(expanded=open,onDismissRequest={open=false}){
            options.forEach{(id,title)->DropdownMenuItem(text={Text(title)},onClick={open=false;onSelect(id)})}
        }
    }
}

/** Only applied explicitly or at creation; never replaces a historical inspector. */
internal fun withProDefaultInspector(d:CustomDocument,settings:fi.vladi.valvontapoytakirja.model.AppSettings,
    onlyInspector:fi.vladi.valvontapoytakirja.model.InspectorProfile?=null):CustomDocument{
    if(proPartyValue(d,"inspector").isNotBlank())return d
    val name=onlyInspector?.name?:settings.inspectorName
    if(name.isBlank())return d
    val certificate=onlyInspector?.certificateNumber?:settings.inspectorCertificateNumber
    val details=listOf(name,certificate,onlyInspector?.phone?:settings.inspectorPhone,onlyInspector?.email?:settings.inspectorEmail)
        .filter{it.isNotBlank()}.joinToString("\n")
    return d.copy(inspectorId=onlyInspector?.id.orEmpty(),inspectorText=details,values=d.values+mapOf("project/inspector" to details,"project/certificate" to certificate))
}
internal fun proCustomerPdfValue(d:CustomDocument):String =
    if(d.customerId.isNotBlank() && d.customerText.isNotBlank())d.customerText else proPartyValue(d,"customer")
