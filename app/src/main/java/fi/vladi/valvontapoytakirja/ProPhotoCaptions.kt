package fi.vladi.valvontapoytakirja

private fun captionKey(field:String,name:String)=field+"/photo-caption/"+name
internal fun proPhotoCaption(d:CustomDocument,field:String,name:String)=d.values[captionKey(field,name)].orEmpty()
internal fun setProPhotoCaption(d:CustomDocument,field:String,name:String,value:String):CustomDocument {
    if(name !in d.attachments[field].orEmpty())return d
    val key=captionKey(field,name)
    return d.copy(values=if(value.isBlank())d.values-key else d.values+(key to value))
}
internal fun replaceProPhoto(d:CustomDocument,field:String,old:String,new:String):CustomDocument {
    val images=d.attachments[field].orEmpty()
    if(old !in images || new in images)return d
    val caption=proPhotoCaption(d,field,old)
    val next=d.copy(attachments=d.attachments+(field to images.map{if(it==old)new else it}),
        values=d.values-captionKey(field,old))
    return setProPhotoCaption(next,field,new,caption)
}
