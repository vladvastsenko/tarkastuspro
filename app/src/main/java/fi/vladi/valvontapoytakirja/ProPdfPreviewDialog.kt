package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.geometry.Offset
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.pdfProgressText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import java.io.File

internal data class ProPreviewPage(val index:Int,val count:Int,val bitmap:Bitmap)

/** Only one bounded page is decoded, never an entire report's photos or page bitmaps. */
internal fun readProPreviewPage(file:File,index:Int):ProPreviewPage{
    val fd=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY)
    val renderer=try{PdfRenderer(fd)}catch(error:Throwable){fd.close();throw error}
    return renderer.use{
        val count=it.pageCount
        require(count>0)
        val actual=index.coerceIn(0,count-1)
        it.openPage(actual).use{page->
            val scale=minOf(1600f/page.width,2200f/page.height,3f)
            val bitmap=Bitmap.createBitmap((page.width*scale).toInt().coerceAtLeast(1),(page.height*scale).toInt().coerceAtLeast(1),Bitmap.Config.ARGB_8888)
            try{
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                ProPreviewPage(actual,count,bitmap)
            }catch(error:Throwable){bitmap.recycle();throw error}
        }
    }
}

/** Private preview file belongs to this dialog; dismissing never exports or counts it. */
@Composable
internal fun ProPdfPreviewDialog(file:File,onClose:()->Unit){
    var index by remember(file){mutableIntStateOf(0)}
    var current by remember(file){mutableStateOf<ProPreviewPage?>(null)}
    var failed by remember(file){mutableStateOf(false)}
    var loading by remember(file){mutableStateOf(true)}
    var zoom by remember(file,index){mutableFloatStateOf(1f)}
    var pan by remember(file,index){mutableStateOf(Offset.Zero)}
    val context=LocalContext.current
    val language=AppLanguage.selected(context)
    DisposableEffect(file){onDispose{file.delete()}}
    val bitmap=current?.bitmap
    DisposableEffect(bitmap){onDispose{bitmap?.recycle()}}
    LaunchedEffect(file,index){
        loading=true;failed=false
        var decoded:ProPreviewPage?=null
        try{
            withContext(Dispatchers.IO){decoded=readProPreviewPage(file,index)}
            current=decoded
            decoded=null
        }catch(cancelled:CancellationException){throw cancelled}
        catch(error:Exception){current=null;failed=true}
        finally{decoded?.bitmap?.recycle();loading=false}
    }
    Dialog(onDismissRequest=onClose,properties=DialogProperties(usePlatformDefaultWidth=false)){
        Surface(Modifier.fillMaxSize()){
            Column(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    OutlinedButton(onClick=onClose,modifier=Modifier.testTag("pro-preview-close")){Text(stringResource(R.string.ui_back))}
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment=Alignment.End){
                        Text(stringResource(R.string.ui_preview_pdf),style=MaterialTheme.typography.titleMedium)
                        Text(fi.vladi.tarkastuspoytakirja.pdf.pdfOutputSize(context,file),style=MaterialTheme.typography.labelMedium)
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth().clipToBounds(),contentAlignment=Alignment.Center){
                    if(loading)CircularProgressIndicator()
                    else if(failed)Text(pdfProgressText(language).error,color=MaterialTheme.colorScheme.error)
                    else current?.let{page->
                        Box(Modifier.fillMaxSize().pointerInput(file,index){
                            detectTransformGestures{_,movement,factor,_->
                                val next=(zoom*factor).coerceIn(1f,4f)
                                zoom=next
                                val maxX=size.width*(next-1f)/2f
                                val maxY=size.height*(next-1f)/2f
                                pan=Offset((pan.x+movement.x).coerceIn(-maxX,maxX),(pan.y+movement.y).coerceIn(-maxY,maxY))
                            }
                        }){
                            Image(page.bitmap.asImageBitmap(),contentDescription="${page.index+1} / ${page.count}",
                                modifier=Modifier.fillMaxSize().testTag("pro-preview-page").graphicsLayer{scaleX=zoom;scaleY=zoom;translationX=pan.x;translationY=pan.y},
                                contentScale=ContentScale.Fit)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
                    OutlinedButton(onClick={index--},enabled=!loading && index>0,modifier=Modifier.testTag("pro-preview-previous")){Text("‹")}
                    Text(current?.let{"${it.index+1} / ${it.count}"}.orEmpty())
                    OutlinedButton(onClick={index++},enabled=!loading && current?.let{it.index+1<it.count}==true,modifier=Modifier.testTag("pro-preview-next")){Text("›")}
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center){
                    TextButton(onClick={zoom=(zoom-0.5f).coerceAtLeast(1f);pan=Offset.Zero},enabled=!loading&&zoom>1f){Text("−")}
                    TextButton(onClick={zoom=1f;pan=Offset.Zero},enabled=!loading){Text("${(zoom*100).toInt()}%")}
                    TextButton(onClick={zoom=(zoom+0.5f).coerceAtMost(4f);pan=Offset.Zero},enabled=!loading&&zoom<4f){Text("+")}
                }
            }
        }
    }
}
