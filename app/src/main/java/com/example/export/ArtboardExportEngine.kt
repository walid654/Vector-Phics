package com.example.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.max
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withSave
import com.example.model.BrushKind
import com.example.model.CanvasTextAlign
import com.example.model.DesignDocument
import com.example.model.DesignPage
import com.example.model.DrawStrokeElement
import com.example.model.ElementBlendMode
import com.example.model.ElementEffect
import com.example.model.ExportFormat
import com.example.model.ExportQualityOption
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.StudioFonts
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.VectorAnchorNode
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.ui.components.VectorIconPathCache
import com.example.ui.components.buildVectorIconSvgInner
import com.example.ui.components.drawVectorIconToAndroidCanvas
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ExportResult(
  val savedUri: Uri,
  val shareUri: Uri,
  val fileName: String,
  val format: ExportFormat,
  val widthPx: Int,
  val heightPx: Int,
)

object ArtboardExportEngine {

  suspend fun exportDesign(
    context: Context,
    design: DesignDocument,
    format: ExportFormat = ExportFormat.PNG,
    scaleMultiplier: Float = 1f,
    qualityOption: ExportQualityOption = ExportQualityOption.HIGH,
    transparentBackground: Boolean = false,
  ): Result<ExportResult> =
    withContext(Dispatchers.IO) {
      try {
        val targetW = (design.widthPx * scaleMultiplier).toInt().coerceIn(64, 4096)
        val targetH = (design.heightPx * scaleMultiplier).toInt().coerceIn(64, 4096)

        val safeTitle =
          design.title
            .replace(Regex("[^a-zA-Z0-9_\\-]+"), "_")
            .trim('_')
            .ifEmpty { "vector_phics_design" }
        val fileName = "${safeTitle}_${System.currentTimeMillis()}.${format.extension}"

        val cacheDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val shareFile = File(cacheDir, fileName)

        when (format) {
          ExportFormat.PNG -> {
            val bitmap =
              renderPageToBitmap(
                context = context,
                page = design.activePage,
                artboardWidth = design.widthPx,
                artboardHeight = design.heightPx,
                outputWidth = targetW,
                outputHeight = targetH,
                transparentBackground = transparentBackground,
              )
            FileOutputStream(shareFile).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
            bitmap.recycle()
          }
          ExportFormat.JPG -> {
            val bitmap =
              renderPageToBitmap(
                context = context,
                page = design.activePage,
                artboardWidth = design.widthPx,
                artboardHeight = design.heightPx,
                outputWidth = targetW,
                outputHeight = targetH,
                transparentBackground = false,
              )
            FileOutputStream(shareFile).use { out ->
              bitmap.compress(Bitmap.CompressFormat.JPEG, qualityOption.qualityPercent, out)
            }
            bitmap.recycle()
          }
          ExportFormat.WEBP -> {
            val bitmap =
              renderPageToBitmap(
                context = context,
                page = design.activePage,
                artboardWidth = design.widthPx,
                artboardHeight = design.heightPx,
                outputWidth = targetW,
                outputHeight = targetH,
                transparentBackground = transparentBackground,
              )
            @Suppress("DEPRECATION")
            val webpFmt =
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Bitmap.CompressFormat.WEBP_LOSSY
              else Bitmap.CompressFormat.WEBP
            FileOutputStream(shareFile).use { out ->
              bitmap.compress(webpFmt, qualityOption.qualityPercent, out)
            }
            bitmap.recycle()
          }
          ExportFormat.PDF -> {
            writePdfFile(context, design, targetW, targetH, shareFile)
          }
          ExportFormat.SVG -> {
            val svgText = buildSvgDocument(design.activePage, design.widthPx, design.heightPx, transparentBackground)
            shareFile.writeText(svgText, Charsets.UTF_8)
          }
          ExportFormat.GIF -> {
            writeAnimatedGif(context, design, shareFile)
          }
          ExportFormat.PPTX -> {
            writePptxFile(context, design, targetW, targetH, shareFile)
          }
          ExportFormat.MP4 -> {
            writeMp4Video(context, design, shareFile)
          }
        }

        val shareUri =
          FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", shareFile)

        val mediaUri = saveExportedFileToPublicStore(context, shareFile, fileName, format) ?: shareUri

        Result.success(ExportResult(mediaUri, shareUri, fileName, format, targetW, targetH))
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  suspend fun exportActivePageAsPng(
    context: Context,
    design: DesignDocument,
    scaleMultiplier: Float = 1f,
  ): Result<ExportResult> =
    exportDesign(
      context = context,
      design = design,
      format = ExportFormat.PNG,
      scaleMultiplier = scaleMultiplier,
      qualityOption = ExportQualityOption.HIGH,
      transparentBackground = false,
    )

  fun createShareIntent(shareUri: Uri, title: String, mimeType: String = "image/png"): Intent {
    return Intent(Intent.ACTION_SEND).apply {
      type = mimeType
      putExtra(Intent.EXTRA_STREAM, shareUri)
      putExtra(Intent.EXTRA_SUBJECT, title)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
  }

  private fun saveExportedFileToPublicStore(
    context: Context,
    sourceFile: File,
    fileName: String,
    format: ExportFormat,
  ): Uri? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
    return try {
      val resolver = context.contentResolver
      val (collection, relPath) =
        when (format) {
          ExportFormat.PNG,
          ExportFormat.JPG,
          ExportFormat.WEBP,
          ExportFormat.GIF ->
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_PICTURES}/VectorPhics"
          ExportFormat.MP4 ->
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_MOVIES}/VectorPhics"
          ExportFormat.PDF,
          ExportFormat.SVG,
          ExportFormat.PPTX ->
            MediaStore.Downloads.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_DOWNLOADS}/VectorPhics"
        }

      val values =
        ContentValues().apply {
          put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
          put(MediaStore.MediaColumns.MIME_TYPE, format.mimeType)
          put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
          put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
      val uri = resolver.insert(collection, values)
      if (uri != null) {
        resolver.openOutputStream(uri)?.use { out ->
          FileInputStream(sourceFile).use { input -> input.copyTo(out) }
        }
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
      }
      uri
    } catch (_: Exception) {
      null
    }
  }

  private fun writePdfFile(
    context: Context,
    design: DesignDocument,
    pageW: Int,
    pageH: Int,
    outFile: File,
  ) {
    val pdf = PdfDocument()
    design.pages.forEachIndexed { idx, page ->
      val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, idx + 1).create()
      val pdfPage = pdf.startPage(pageInfo)
      val bmp = renderPageToBitmap(context, page, design.widthPx, design.heightPx, pageW, pageH)
      pdfPage.canvas.drawBitmap(bmp, 0f, 0f, null)
      bmp.recycle()
      pdf.finishPage(pdfPage)
    }
    FileOutputStream(outFile).use { pdf.writeTo(it) }
    pdf.close()
  }

  private fun writePptxFile(
    context: Context,
    design: DesignDocument,
    slideW: Int,
    slideH: Int,
    outFile: File,
  ) {
    val cxEmu = (slideW * 9525L).coerceIn(914400L, 18288000L)
    val cyEmu = (slideH * 9525L).coerceIn(914400L, 18288000L)
    val page = design.activePage
    val bmp = renderPageToBitmap(context, page, design.widthPx, design.heightPx, slideW, slideH)
    val pngBytes =
      ByteArrayOutputStream().use { bos ->
        bmp.compress(Bitmap.CompressFormat.PNG, 100, bos)
        bos.toByteArray()
      }
    bmp.recycle()

    ZipOutputStream(FileOutputStream(outFile)).use { zip ->
      fun putText(entryName: String, content: String) {
        zip.putNextEntry(ZipEntry(entryName))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
      }

      putText(
        "[Content_Types].xml",
        """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
          <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
          <Default Extension="xml" ContentType="application/xml"/>
          <Default Extension="png" ContentType="image/png"/>
          <Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>
          <Override PartName="/ppt/slides/slide1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>
        </Types>
        """.trimIndent(),
      )

      putText(
        "_rels/.rels",
        """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/>
        </Relationships>
        """.trimIndent(),
      )

      putText(
        "ppt/presentation.xml",
        """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <p:presentation xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
          <p:sldIdLst><p:sldId id="256" r:id="rId1"/></p:sldIdLst>
          <p:sldSz cx="$cxEmu" cy="$cyEmu" type="custom"/>
        </p:presentation>
        """.trimIndent(),
      )

      putText(
        "ppt/_rels/presentation.xml.rels",
        """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide1.xml"/>
        </Relationships>
        """.trimIndent(),
      )

      putText(
        "ppt/slides/slide1.xml",
        """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <p:sld xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
          <p:cSld>
            <p:spTree>
              <p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>
              <p:grpSpPr/>
              <p:pic>
                <p:nvPicPr><p:cNvPr id="2" name="SlideImage"/><p:cNvPicPr/><p:nvPr/></p:nvPicPr>
                <p:blipFill><a:blip r:embed="rId1"/><a:stretch><a:fillRect/></a:stretch></p:blipFill>
                <p:spPr>
                  <a:xfrm><a:off x="0" y="0"/><a:ext cx="$cxEmu" cy="$cyEmu"/></a:xfrm>
                  <a:prstGeom prst="rect"><a:avLst/></a:prstGeom>
                </p:spPr>
              </p:pic>
            </p:spTree>
          </p:cSld>
        </p:sld>
        """.trimIndent(),
      )

      putText(
        "ppt/slides/_rels/slide1.xml.rels",
        """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="../media/image1.png"/>
        </Relationships>
        """.trimIndent(),
      )

      zip.putNextEntry(ZipEntry("ppt/media/image1.png"))
      zip.write(pngBytes)
      zip.closeEntry()
    }
  }

  private fun writeAnimatedGif(context: Context, design: DesignDocument, outFile: File) {
    val maxDim = 480f
    val scale = min(maxDim / design.widthPx, maxDim / design.heightPx).coerceAtMost(1f)
    val gw = (design.widthPx * scale).toInt().coerceAtLeast(64)
    val gh = (design.heightPx * scale).toInt().coerceAtLeast(64)

    val baseBmp = renderPageToBitmap(context, design.activePage, design.widthPx, design.heightPx, gw, gh)
    val frames =
      (0 until 6).map { frameIdx ->
        val zoom = 1f + (frameIdx * 0.012f)
        val frameBmp = Bitmap.createBitmap(gw, gh, Bitmap.Config.ARGB_8888)
        val c = Canvas(frameBmp)
        c.drawColor(safeParseColorInt(design.activePage.backgroundColorHex, android.graphics.Color.WHITE))
        c.withSave {
          scale(zoom, zoom, gw / 2f, gh / 2f)
          drawBitmap(baseBmp, 0f, 0f, null)
        }
        frameBmp
      }
    baseBmp.recycle()

    FileOutputStream(outFile).use { out ->
      SimpleGifEncoder(gw, gh, delayCs = 22).encode(frames, out)
    }
    frames.forEach { it.recycle() }
  }

  private fun writeMp4Video(context: Context, design: DesignDocument, outFile: File) {
    val maxDim = 720f
    val scale = min(maxDim / design.widthPx, maxDim / design.heightPx).coerceAtMost(1f)
    val vw = (((design.widthPx * scale).toInt().coerceAtLeast(128)) / 16) * 16
    val vh = (((design.heightPx * scale).toInt().coerceAtLeast(128)) / 16) * 16

    val bmp = renderPageToBitmap(context, design.activePage, design.widthPx, design.heightPx, vw, vh)
    val format =
      MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, vw, vh).apply {
        setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
        setInteger(MediaFormat.KEY_BIT_RATE, 2_000_000)
        setInteger(MediaFormat.KEY_FRAME_RATE, 15)
        setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
      }

    val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
    val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    var trackIndex = -1
    var muxerStarted = false

    try {
      codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
      val surface = codec.createInputSurface()
      codec.start()

      val bufferInfo = MediaCodec.BufferInfo()
      val totalFrames = 30
      val frameDurationUs = 1_000_000L / 15L

      for (i in 0..totalFrames) {
        if (i < totalFrames) {
          val canvas = surface.lockCanvas(null)
          canvas.drawColor(safeParseColorInt(design.activePage.backgroundColorHex, android.graphics.Color.WHITE))
          val zoom = 1f + (i / totalFrames.toFloat()) * 0.04f
          canvas.withSave {
            scale(zoom, zoom, vw / 2f, vh / 2f)
            drawBitmap(bmp, 0f, 0f, null)
          }
          surface.unlockCanvasAndPost(canvas)
        } else {
          codec.signalEndOfInputStream()
        }

        while (true) {
          val outIndex = codec.dequeueOutputBuffer(bufferInfo, 10_000)
          if (outIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
            if (i < totalFrames) break else continue
          } else if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
            trackIndex = muxer.addTrack(codec.outputFormat)
            muxer.start()
            muxerStarted = true
          } else if (outIndex >= 0) {
            val encoded = codec.getOutputBuffer(outIndex)
            if (encoded != null && bufferInfo.size > 0 && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && muxerStarted) {
              encoded.position(bufferInfo.offset)
              encoded.limit(bufferInfo.offset + bufferInfo.size)
              bufferInfo.presentationTimeUs = i * frameDurationUs
              muxer.writeSampleData(trackIndex, encoded, bufferInfo)
            }
            codec.releaseOutputBuffer(outIndex, false)
            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
          }
        }
      }
      surface.release()
    } finally {
      bmp.recycle()
      try {
        codec.stop()
      } catch (_: Exception) {}
      try {
        codec.release()
      } catch (_: Exception) {}
      try {
        if (muxerStarted) muxer.stop()
      } catch (_: Exception) {}
      try {
        muxer.release()
      } catch (_: Exception) {}
    }
  }

  fun buildSvgDocument(
    page: DesignPage,
    width: Int,
    height: Int,
    transparentBackground: Boolean = false,
  ): String {
    val sb = StringBuilder()
    sb.append("""<svg xmlns="http://www.w3.org/2000/svg" width="$width" height="$height" viewBox="0 0 $width $height">""")
    if (!transparentBackground) {
      sb.append("""<rect width="100%" height="100%" fill="${escapeXml(page.backgroundColorHex)}"/>""")
    }

    page.elements.filter { it.isVisible }.forEach { el ->
      val cx = el.x + el.width / 2f
      val cy = el.y + el.height / 2f
      val blendStyle =
        if (el.blendMode != ElementBlendMode.NORMAL) {
          """ style="mix-blend-mode:${el.blendMode.toCssMixBlendMode()}""""
        } else ""
      val flipTransform =
        if (el.flipX || el.flipY) {
          val sx = if (el.flipX) -1 else 1
          val sy = if (el.flipY) -1 else 1
          " translate($cx $cy) scale($sx $sy) translate(${-cx} ${-cy})"
        } else ""
      sb.append("""<g opacity="${el.opacity}"$blendStyle transform="rotate(${el.rotationDeg} $cx $cy)$flipTransform translate(${el.x} ${el.y})">""")
      when (el) {
        is ShapeElement -> {
          when (el.shapeKind) {
            ShapeKind.RECTANGLE,
            ShapeKind.ROUNDED_RECT,
            ShapeKind.PILL -> {
              val rx =
                when (el.shapeKind) {
                  ShapeKind.PILL -> min(el.width, el.height) / 2f
                  ShapeKind.ROUNDED_RECT -> max(min(el.width, el.height) * 0.22f, el.cornerRadiusDp * 2f)
                  else -> el.cornerRadiusDp * 2f
                }
              sb.append("""<rect width="${el.width}" height="${el.height}" rx="$rx" fill="${escapeXml(el.fillColorHex)}"/>""")
            }
            ShapeKind.CIRCLE,
            ShapeKind.OVAL ->
              sb.append("""<ellipse cx="${el.width / 2f}" cy="${el.height / 2f}" rx="${el.width / 2f}" ry="${el.height / 2f}" fill="${escapeXml(el.fillColorHex)}"/>""")
            ShapeKind.TRIANGLE ->
              sb.append("""<polygon points="${el.width / 2f},0 ${el.width},${el.height} 0,${el.height}" fill="${escapeXml(el.fillColorHex)}"/>""")
            ShapeKind.DIAMOND ->
              sb.append("""<polygon points="${el.width / 2f},0 ${el.width},${el.height / 2f} ${el.width / 2f},${el.height} 0,${el.height / 2f}" fill="${escapeXml(el.fillColorHex)}"/>""")
            ShapeKind.LINE,
            ShapeKind.DASHED_LINE,
            ShapeKind.DOTTED_LINE -> {
              val dash =
                when (el.shapeKind) {
                  ShapeKind.DASHED_LINE -> """ stroke-dasharray="18 12""""
                  ShapeKind.DOTTED_LINE -> """ stroke-dasharray="4 10" stroke-linecap="round""""
                  else -> """ stroke-linecap="round""""
                }
              sb.append("""<line x1="0" y1="${el.height / 2f}" x2="${el.width}" y2="${el.height / 2f}" stroke="${escapeXml(el.fillColorHex)}" stroke-width="${el.strokeWidthDp.coerceAtLeast(4f) * 2}"$dash/>""")
            }
            else ->
              sb.append("""<rect width="${el.width}" height="${el.height}" rx="${el.cornerRadiusDp}" fill="${escapeXml(el.fillColorHex)}"/>""")
          }
          if (el.labelText.isNotBlank()) {
            sb.append("""<text x="${el.width / 2f}" y="${el.height / 2f}" text-anchor="middle" dominant-baseline="middle" fill="${escapeXml(el.labelColorHex)}" font-size="${el.labelFontSizeSp}">${escapeXml(el.labelText)}</text>""")
          }
        }
        is TextElement -> {
          if (!el.backgroundColorHex.isNullOrBlank()) {
            sb.append("""<rect width="${el.width}" height="${el.height}" rx="${el.backgroundCornerRadiusDp}" fill="${escapeXml(el.backgroundColorHex)}"/>""")
          }
          val tx =
            when (el.textAlign) {
              CanvasTextAlign.LEFT -> if (!el.backgroundColorHex.isNullOrBlank()) 12f else 0f
              CanvasTextAlign.CENTER -> el.width / 2f
              CanvasTextAlign.RIGHT -> if (!el.backgroundColorHex.isNullOrBlank()) el.width - 12f else el.width
            }
          val anchor =
            when (el.textAlign) {
              CanvasTextAlign.LEFT -> "start"
              CanvasTextAlign.CENTER -> "middle"
              CanvasTextAlign.RIGHT -> "end"
            }
          val strokeAttr =
            if (!el.strokeColorHex.isNullOrBlank() && el.strokeWidthDp > 0f) {
              """ stroke="${escapeXml(el.strokeColorHex)}" stroke-width="${el.strokeWidthDp * 2f}" paint-order="stroke fill""""
            } else ""
          sb.append(
            """<text x="$tx" y="${el.fontSizeSp}" text-anchor="$anchor" fill="${escapeXml(el.colorHex)}"$strokeAttr font-size="${el.fontSizeSp}" font-weight="${if (el.isBold) "bold" else "normal"}">${escapeXml(el.formattedDisplayText())}</text>"""
          )
        }
        is ImageElement -> {
          val bytes =
            try {
              File(el.localFilePath).takeIf { it.exists() }?.readBytes()
            } catch (_: Exception) {
              null
            }
          if (bytes != null) {
            val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            sb.append("""<image href="data:image/png;base64,$b64" width="${el.width}" height="${el.height}" preserveAspectRatio="xMidYMid slice"/>""")
          }
        }
        is DrawStrokeElement -> {
          if (el.points.isNotEmpty()) {
            val d =
              el.points.mapIndexed { idx, p ->
                val cmd = if (idx == 0) "M" else "L"
                "$cmd${p.xFraction * el.width} ${p.yFraction * el.height}"
              }.joinToString(" ")
            sb.append("""<path d="$d" fill="none" stroke="${escapeXml(el.colorHex)}" stroke-width="${el.strokeWidthPx}" stroke-linecap="round" stroke-linejoin="round"/>""")
          }
        }
        is TableElement -> {
          sb.append("""<rect width="${el.width}" height="${el.height}" fill="${escapeXml(el.fillColorHex)}" stroke="${escapeXml(el.borderColorHex)}" stroke-width="${el.borderWidthDp * 2}"/>""")
        }
        is VectorPathElement -> {
          val compoundD = el.compoundSvgPath
          if (!compoundD.isNullOrBlank()) {
            val fillAttr = if (el.isClosed && !el.fillColorHex.isNullOrBlank()) escapeXml(el.fillColorHex) else "none"
            val sx = el.width / 1000f
            val sy = el.height / 1000f
            sb.append("""<g transform="scale($sx $sy)"><path d="${escapeXml(compoundD)}" fill="$fillAttr" fill-rule="evenodd" stroke="${escapeXml(el.strokeColorHex)}" stroke-width="${el.strokeWidthDp * 2}" stroke-linecap="round" stroke-linejoin="round"/></g>""")
          } else if (el.nodes.isNotEmpty()) {
            val d = buildSvgVectorPath(el.nodes, el.isClosed, el.width, el.height)
            val fillAttr = if (el.isClosed && !el.fillColorHex.isNullOrBlank()) escapeXml(el.fillColorHex) else "none"
            sb.append("""<path d="$d" fill="$fillAttr" stroke="${escapeXml(el.strokeColorHex)}" stroke-width="${el.strokeWidthDp * 2}" stroke-linecap="round" stroke-linejoin="round"/>""")
          }
        }
        is VectorIconElement -> {
          sb.append(buildVectorIconSvgInner(el, ::escapeXml))
        }
      }
      sb.append("</g>")
    }
    sb.append("</svg>")
    return sb.toString()
  }

  private fun escapeXml(s: String): String =
    s.replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")

  fun renderPageToBitmap(
    context: Context,
    page: DesignPage,
    artboardWidth: Int,
    artboardHeight: Int,
    outputWidth: Int = artboardWidth,
    outputHeight: Int = artboardHeight,
    transparentBackground: Boolean = false,
  ): Bitmap {
    val bitmap = Bitmap.createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val scaleX = outputWidth.toFloat() / artboardWidth.toFloat()
    val scaleY = outputHeight.toFloat() / artboardHeight.toFloat()
    canvas.scale(scaleX, scaleY)

    if (!transparentBackground) {
      canvas.drawColor(safeParseColorInt(page.backgroundColorHex, android.graphics.Color.WHITE))
    }

    page.elements.filter { it.isVisible }.forEach { element ->
      canvas.withSave {
        val cx = element.x + element.width / 2f
        val cy = element.y + element.height / 2f
        rotate(element.rotationDeg, cx, cy)
        if (element.flipX || element.flipY) {
          scale(if (element.flipX) -1f else 1f, if (element.flipY) -1f else 1f, cx, cy)
        }
        translate(element.x, element.y)

        val blendLayerId =
          if (element.blendMode != ElementBlendMode.NORMAL) {
            val layerPaint = Paint().applyBlendMode(element.blendMode)
            saveLayer(0f, 0f, element.width, element.height, layerPaint)
          } else {
            -1
          }

        when (element) {
          is ShapeElement -> drawShape(context, this, element)
          is ImageElement -> drawImage(this, element)
          is TextElement -> drawText(context, this, element)
          is DrawStrokeElement -> drawStroke(this, element)
          is TableElement -> drawTable(this, element)
          is VectorPathElement -> drawVectorPath(this, element)
          is VectorIconElement -> drawVectorIconToAndroidCanvas(this, element)
        }

        if (blendLayerId != -1) {
          restoreToCount(blendLayerId)
        }
      }
    }
    return bitmap
  }

  private fun drawImage(canvas: Canvas, imgEl: ImageElement) {
    val file = File(imgEl.localFilePath)
    val bmp = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    val rect = RectF(0f, 0f, imgEl.width, imgEl.height)
    val r = (imgEl.cornerRadiusDp * 2f).coerceAtMost(min(imgEl.width, imgEl.height) / 2f)
    val clipPath = Path().apply { addRoundRect(rect, r, r, Path.Direction.CW) }

    canvas.withSave {
      clipPath(clipPath)
      if (bmp != null) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
          alpha = (imgEl.opacity * 255).toInt().coerceIn(0, 255)
        }
        drawBitmap(bmp, null, rect, paint)
        bmp.recycle()
      } else {
        drawColor(0xFFE2E8F0.toInt())
      }
    }
    if (imgEl.borderWidthDp > 0f) {
      val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = imgEl.borderWidthDp * 2f
        color = safeParseColorInt(imgEl.borderColorHex, android.graphics.Color.BLACK)
        alpha = (imgEl.opacity * 255).toInt().coerceIn(0, 255)
      }
      canvas.drawRoundRect(rect, r, r, bp)
    }
  }

  private fun drawShape(context: Context, canvas: Canvas, shape: ShapeElement) {
    val alphaInt = (shape.opacity * 255).toInt().coerceIn(0, 255)
    val w = shape.width
    val h = shape.height
    val baseFill =
      if (shape.isFrame) 0xFFDBEAFE.toInt()
      else safeParseColorInt(shape.fillColorHex, 0xFFCBD5E1.toInt())
    val fillPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = baseFill
        alpha = alphaInt
        shader =
          buildExportGradientShader(
            baseHex = shape.fillColorHex,
            endHex = shape.gradientHexEnd,
            stopsHex = shape.gradientStopsHex,
            angleDeg = shape.gradientAngleDeg,
            isRadial = shape.isRadialGradient,
            w = w,
            h = h,
            fallback = baseFill,
          )
      }
    val effectiveStrokeStyle =
      when (shape.shapeKind) {
        ShapeKind.DASHED_LINE -> StrokeStyle.DASHED
        ShapeKind.DOTTED_LINE -> StrokeStyle.DOTTED
        else -> shape.strokeStyle
      }
    val dashEffect =
      when (effectiveStrokeStyle) {
        StrokeStyle.SOLID -> null
        StrokeStyle.DASHED -> DashPathEffect(floatArrayOf(22f, 14f), 0f)
        StrokeStyle.DOTTED -> DashPathEffect(floatArrayOf(6f, 12f), 0f)
      }
    val strokePaint =
      if (shape.strokeWidthDp > 0f) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = shape.strokeWidthDp * 2f
          color = safeParseColorInt(shape.strokeColorHex, android.graphics.Color.BLACK)
          alpha = alphaInt
          pathEffect = dashEffect
        }
      } else null

    val rect = RectF(0f, 0f, w, h)
    val shapePath: Path? = buildAndroidShapePath(shape, w, h)

    val frameBmp = shape.frameImagePath?.let { p -> File(p).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) } }
    if (shape.isFrame && frameBmp != null && shapePath != null) {
      canvas.withSave {
        clipPath(shapePath)
        drawBitmap(frameBmp, null, rect, Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = alphaInt })
        frameBmp.recycle()
      }
      strokePaint?.let { canvas.drawPath(shapePath, it) }
    } else if (shapePath != null) {
      canvas.drawPath(shapePath, fillPaint)
      strokePaint?.let { canvas.drawPath(shapePath, it) }
    } else {
      val linePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = (shape.strokeWidthDp.coerceAtLeast(4f)) * 2f
          strokeCap = Paint.Cap.ROUND
          color = baseFill
          alpha = alphaInt
          pathEffect = dashEffect
        }
      canvas.drawLine(0f, h / 2f, w, h / 2f, linePaint)
    }

    if (shape.labelText.isNotBlank()) {
      val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = safeParseColorInt(shape.labelColorHex, android.graphics.Color.BLACK)
        alpha = alphaInt
        textSize = shape.labelFontSizeSp
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
      val layout =
        StaticLayout.Builder.obtain(shape.labelText, 0, shape.labelText.length, tp, w.toInt().coerceAtLeast(24))
          .setAlignment(Layout.Alignment.ALIGN_CENTER)
          .build()
      canvas.withSave {
        translate(0f, ((h - layout.height) / 2f).coerceAtLeast(0f))
        layout.draw(this)
      }
    }
  }

  private fun drawStroke(canvas: Canvas, stroke: DrawStrokeElement) {
    if (stroke.points.isEmpty()) return
    val w = stroke.width
    val h = stroke.height
    val baseColor = safeParseColorInt(stroke.colorHex, android.graphics.Color.BLACK)
    val baseAlpha = (stroke.opacity * 255).toInt().coerceIn(0, 255)
    val mult =
      when (stroke.brushKind) {
        BrushKind.PEN -> 1f
        BrushKind.MARKER -> 1.8f
        BrushKind.HIGHLIGHTER -> 3.0f
      }
    val paint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke.strokeWidthPx * mult
        strokeCap = if (stroke.brushKind == BrushKind.HIGHLIGHTER) Paint.Cap.SQUARE else Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = baseColor
        alpha = if (stroke.brushKind == BrushKind.HIGHLIGHTER) (baseAlpha * 0.42f).toInt() else baseAlpha
      }

    if (stroke.points.size == 1) {
      paint.style = Paint.Style.FILL
      val p = stroke.points.first()
      canvas.drawCircle(p.xFraction * w, p.yFraction * h, paint.strokeWidth / 2f, paint)
      return
    }

    val path = Path()
    val first = stroke.points.first()
    path.moveTo(first.xFraction * w, first.yFraction * h)
    for (i in 1 until stroke.points.size) {
      val prev = stroke.points[i - 1]
      val curr = stroke.points[i]
      val px = prev.xFraction * w
      val py = prev.yFraction * h
      val cx = curr.xFraction * w
      val cy = curr.yFraction * h
      path.quadTo(px, py, (px + cx) / 2f, (py + cy) / 2f)
    }
    val last = stroke.points.last()
    path.lineTo(last.xFraction * w, last.yFraction * h)
    canvas.drawPath(path, paint)
  }

  private fun drawTable(canvas: Canvas, table: TableElement) {
    val alphaInt = (table.opacity * 255).toInt().coerceIn(0, 255)
    val fillPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = safeParseColorInt(table.fillColorHex, android.graphics.Color.WHITE)
        alpha = alphaInt
      }
    val borderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = table.borderWidthDp * 2f
        color = safeParseColorInt(table.borderColorHex, android.graphics.Color.BLACK)
        alpha = alphaInt
      }
    val w = table.width
    val h = table.height
    canvas.drawRect(0f, 0f, w, h, fillPaint)
    canvas.drawRect(0f, 0f, w, h, borderPaint)
    for (r in 1 until table.rows) {
      val y = h * r / table.rows.toFloat()
      canvas.drawLine(0f, y, w, y, borderPaint)
    }
    for (c in 1 until table.columns) {
      val x = w * c / table.columns.toFloat()
      canvas.drawLine(x, 0f, x, h, borderPaint)
    }

    val cellW = w / table.columns.toFloat()
    val cellH = h / table.rows.toFloat()
    val textPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = safeParseColorInt(table.textColorHex, android.graphics.Color.BLACK)
        alpha = alphaInt
        textSize = min(cellH * 0.35f, 28f)
      }
    for (r in 0 until table.rows) {
      for (c in 0 until table.columns) {
        val text = table.cellAt(r, c)
        if (text.isNotEmpty()) {
          canvas.withSave {
            translate(c * cellW + 8f, r * cellH + cellH * 0.3f)
            val layout =
              StaticLayout.Builder.obtain(text, 0, text.length, textPaint, (cellW - 16f).toInt().coerceAtLeast(16))
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            layout.draw(this)
          }
        }
      }
    }
  }

  private fun drawText(context: Context, canvas: Canvas, textEl: TextElement) {
    val fontOpt = StudioFonts.find(textEl.fontFamilyKey)
    val baseTypeface =
      try {
        ResourcesCompat.getFont(context, fontOpt.resId) ?: Typeface.DEFAULT
      } catch (_: Exception) {
        Typeface.DEFAULT
      }
    val typefaceStyle =
      when {
        textEl.isBold && textEl.isItalic -> Typeface.BOLD_ITALIC
        textEl.isBold -> Typeface.BOLD
        textEl.isItalic -> Typeface.ITALIC
        else -> Typeface.NORMAL
      }

    val alphaInt = (textEl.opacity * 255).toInt().coerceIn(0, 255)
    val hasBg = !textEl.backgroundColorHex.isNullOrBlank()
    if (hasBg) {
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          color = safeParseColorInt(textEl.backgroundColorHex!!, android.graphics.Color.BLACK)
          alpha = alphaInt
        }
      val r = textEl.backgroundCornerRadiusDp.coerceAtLeast(0f)
      canvas.drawRoundRect(RectF(0f, 0f, textEl.width, textEl.height), r, r, bgPaint)
    }

    val baseColor = safeParseColorInt(textEl.colorHex, android.graphics.Color.BLACK)
    val padX = if (hasBg) 12f else 0f
    val padY = if (hasBg) 6f else 0f
    val layoutWidth = (textEl.width - padX * 2f).toInt().coerceAtLeast(24)

    val alignment =
      when (textEl.textAlign) {
        CanvasTextAlign.LEFT -> Layout.Alignment.ALIGN_NORMAL
        CanvasTextAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
        CanvasTextAlign.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
      }
    val displayStr = textEl.formattedDisplayText()

    if (!textEl.strokeColorHex.isNullOrBlank() && textEl.strokeWidthDp > 0f && textEl.effect != ElementEffect.HOLLOW) {
      val outlinePaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.style = Paint.Style.STROKE
          strokeWidth = (textEl.strokeWidthDp * 2.4f).coerceAtLeast(1.5f)
          strokeJoin = Paint.Join.ROUND
          color = safeParseColorInt(textEl.strokeColorHex, android.graphics.Color.BLACK)
          alpha = alphaInt
          textSize = textEl.fontSizeSp
          typeface = Typeface.create(baseTypeface, typefaceStyle)
          isUnderlineText = textEl.isUnderline
          isStrikeThruText = textEl.isStrikethrough
          letterSpacing = textEl.letterSpacingEm
        }
      val outlineLayout =
        StaticLayout.Builder.obtain(displayStr, 0, displayStr.length, outlinePaint, layoutWidth)
          .setAlignment(alignment)
          .setLineSpacing(0f, textEl.lineHeightMultiplier)
          .setIncludePad(false)
          .build()
      canvas.withSave {
        translate(padX, padY)
        outlineLayout.draw(this)
      }
    }

    val textPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = baseColor
        alpha = alphaInt
        textSize = textEl.fontSizeSp
        typeface = Typeface.create(baseTypeface, typefaceStyle)
        isUnderlineText = textEl.isUnderline
        isStrikeThruText = textEl.isStrikethrough
        letterSpacing = textEl.letterSpacingEm
        if (textEl.effect == ElementEffect.HOLLOW) {
          this.style = Paint.Style.STROKE
          strokeWidth = 2.5f
        }
        shader =
          buildExportGradientShader(
            baseHex = textEl.colorHex,
            endHex = textEl.gradientHexEnd,
            stopsHex = textEl.gradientStopsHex,
            angleDeg = textEl.gradientAngleDeg,
            isRadial = textEl.isRadialGradient,
            w = textEl.width,
            h = textEl.height,
            fallback = baseColor,
          )
      }

    val staticLayout =
      StaticLayout.Builder.obtain(displayStr, 0, displayStr.length, textPaint, layoutWidth)
        .setAlignment(alignment)
        .setLineSpacing(0f, textEl.lineHeightMultiplier)
        .setIncludePad(false)
        .build()

    canvas.withSave {
      translate(padX, padY)
      staticLayout.draw(this)
    }
  }

  private fun buildAndroidShapePath(shape: ShapeElement, w: Float, h: Float): Path? {
    val rect = RectF(0f, 0f, w, h)
    return when (shape.shapeKind) {
      ShapeKind.LINE,
      ShapeKind.DASHED_LINE,
      ShapeKind.DOTTED_LINE -> null
      ShapeKind.RECTANGLE -> Path().apply {
        val r = (shape.cornerRadiusDp * 2f).coerceAtMost(min(w, h) / 2f)
        addRoundRect(rect, r, r, Path.Direction.CW)
      }
      ShapeKind.ROUNDED_RECT -> Path().apply {
        val r = max(min(w, h) * 0.22f, shape.cornerRadiusDp * 2f).coerceAtMost(min(w, h) / 2f)
        addRoundRect(rect, r, r, Path.Direction.CW)
      }
      ShapeKind.PILL -> Path().apply {
        val r = min(w, h) / 2f
        addRoundRect(rect, r, r, Path.Direction.CW)
      }
      ShapeKind.CIRCLE -> Path().apply {
        val d = min(w, h)
        val ox = (w - d) / 2f
        val oy = (h - d) / 2f
        addOval(RectF(ox, oy, ox + d, oy + d), Path.Direction.CW)
      }
      ShapeKind.OVAL -> Path().apply { addOval(rect, Path.Direction.CW) }
      ShapeKind.TRIANGLE -> Path().apply {
        moveTo(w / 2f, 0f); lineTo(w, h); lineTo(0f, h); close()
      }
      ShapeKind.DIAMOND -> Path().apply {
        moveTo(w / 2f, 0f); lineTo(w, h / 2f); lineTo(w / 2f, h); lineTo(0f, h / 2f); close()
      }
      ShapeKind.PARALLELOGRAM -> Path().apply {
        moveTo(w * 0.18f, 0f); lineTo(w, 0f); lineTo(w * 0.82f, h); lineTo(0f, h); close()
      }
      ShapeKind.TRAPEZOID -> Path().apply {
        moveTo(w * 0.2f, 0f); lineTo(w * 0.8f, 0f); lineTo(w, h); lineTo(0f, h); close()
      }
      ShapeKind.PENTAGON -> buildPolygonPath(w, h, 5)
      ShapeKind.HEXAGON -> buildPolygonPath(w, h, 6)
      ShapeKind.OCTAGON -> buildPolygonPath(w, h, 8)
      ShapeKind.POLYGON -> buildPolygonPath(w, h, shape.sides.coerceIn(3, 12))
      ShapeKind.STAR -> buildStarPath(w, h, shape.sides.coerceIn(4, 12), 0.42f)
      ShapeKind.STAR_4 -> buildStarPath(w, h, 4, 0.36f)
      ShapeKind.STAR_8 -> buildStarPath(w, h, 8, 0.46f)
      ShapeKind.BURST -> buildStarPath(w, h, 14, 0.68f)
      ShapeKind.HEART -> Path().apply {
        moveTo(w * 0.5f, h * 0.26f)
        cubicTo(w * 0.5f, h * 0.04f, w * 0.1f, h * 0.02f, w * 0.06f, h * 0.36f)
        cubicTo(w * 0.02f, h * 0.62f, w * 0.32f, h * 0.82f, w * 0.5f, h * 0.96f)
        cubicTo(w * 0.68f, h * 0.82f, w * 0.98f, h * 0.62f, w * 0.94f, h * 0.36f)
        cubicTo(w * 0.9f, h * 0.02f, w * 0.5f, h * 0.04f, w * 0.5f, h * 0.26f)
        close()
      }
      ShapeKind.CLOUD -> Path().apply {
        addOval(RectF(w * 0.05f, h * 0.42f, w * 0.46f, h * 0.86f), Path.Direction.CW)
        addOval(RectF(w * 0.22f, h * 0.16f, w * 0.68f, h * 0.68f), Path.Direction.CW)
        addOval(RectF(w * 0.52f, h * 0.32f, w * 0.95f, h * 0.84f), Path.Direction.CW)
        addRoundRect(RectF(w * 0.16f, h * 0.56f, w * 0.86f, h * 0.86f), h * 0.15f, h * 0.15f, Path.Direction.CW)
      }
      ShapeKind.CROSS -> Path().apply {
        moveTo(w * 0.34f, 0f); lineTo(w * 0.66f, 0f)
        lineTo(w * 0.66f, h * 0.34f); lineTo(w, h * 0.34f)
        lineTo(w, h * 0.66f); lineTo(w * 0.66f, h * 0.66f)
        lineTo(w * 0.66f, h); lineTo(w * 0.34f, h)
        lineTo(w * 0.34f, h * 0.66f); lineTo(0f, h * 0.66f)
        lineTo(0f, h * 0.34f); lineTo(w * 0.34f, h * 0.34f)
        close()
      }
      ShapeKind.SHIELD -> Path().apply {
        moveTo(w * 0.5f, 0f)
        lineTo(w * 0.94f, h * 0.16f)
        cubicTo(w * 0.94f, h * 0.58f, w * 0.74f, h * 0.84f, w * 0.5f, h)
        cubicTo(w * 0.26f, h * 0.84f, w * 0.06f, h * 0.58f, w * 0.06f, h * 0.16f)
        close()
      }
      ShapeKind.CRESCENT -> {
        val outer = Path().apply { addOval(rect, Path.Direction.CW) }
        val inner = Path().apply { addOval(RectF(w * 0.28f, -h * 0.06f, w * 1.12f, h * 0.94f), Path.Direction.CW) }
        Path().apply { op(outer, inner, Path.Op.DIFFERENCE) }
      }
      ShapeKind.RING -> Path().apply {
        fillType = Path.FillType.EVEN_ODD
        addOval(rect, Path.Direction.CW)
        addOval(RectF(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.78f), Path.Direction.CW)
      }
      ShapeKind.ARCH -> Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.45f)
        arcTo(RectF(0f, 0f, w, h * 0.9f), 180f, 180f, false)
        lineTo(w, h)
        close()
      }
      ShapeKind.SEMICIRCLE -> Path().apply {
        moveTo(0f, h)
        arcTo(RectF(0f, h * 0.08f, w, h * 1.92f), 180f, 180f, false)
        close()
      }
      ShapeKind.WAVE -> Path().apply {
        moveTo(0f, h * 0.45f)
        cubicTo(w * 0.28f, 0f, w * 0.65f, h * 0.85f, w, h * 0.35f)
        lineTo(w, h); lineTo(0f, h); close()
      }
      ShapeKind.ARROW -> Path().apply {
        val st = h * 0.34f; val sb = h * 0.66f; val hs = w * 0.62f
        moveTo(0f, st); lineTo(hs, st); lineTo(hs, 0f); lineTo(w, h / 2f)
        lineTo(hs, h); lineTo(hs, sb); lineTo(0f, sb); close()
      }
      ShapeKind.LEFT_ARROW -> Path().apply {
        val st = h * 0.34f; val sb = h * 0.66f; val hs = w * 0.38f
        moveTo(0f, h / 2f); lineTo(hs, 0f); lineTo(hs, st); lineTo(w, st)
        lineTo(w, sb); lineTo(hs, sb); lineTo(hs, h); close()
      }
      ShapeKind.UP_ARROW -> Path().apply {
        val sl = w * 0.34f; val sr = w * 0.66f; val hs = h * 0.38f
        moveTo(w / 2f, 0f); lineTo(w, hs); lineTo(sr, hs); lineTo(sr, h)
        lineTo(sl, h); lineTo(sl, hs); lineTo(0f, hs); close()
      }
      ShapeKind.DOWN_ARROW -> Path().apply {
        val sl = w * 0.34f; val sr = w * 0.66f; val hs = h * 0.62f
        moveTo(sl, 0f); lineTo(sr, 0f); lineTo(sr, hs); lineTo(w, hs)
        lineTo(w / 2f, h); lineTo(0f, hs); lineTo(sl, hs); close()
      }
      ShapeKind.DOUBLE_ARROW -> Path().apply {
        val st = h * 0.34f; val sb = h * 0.66f
        moveTo(0f, h / 2f); lineTo(w * 0.25f, h * 0.1f); lineTo(w * 0.25f, st)
        lineTo(w * 0.75f, st); lineTo(w * 0.75f, h * 0.1f); lineTo(w, h / 2f)
        lineTo(w * 0.75f, h * 0.9f); lineTo(w * 0.75f, sb); lineTo(w * 0.25f, sb)
        lineTo(w * 0.25f, h * 0.9f); close()
      }
      ShapeKind.CHEVRON -> Path().apply {
        moveTo(0f, h * 0.15f); lineTo(w * 0.62f, h * 0.15f); lineTo(w, h / 2f)
        lineTo(w * 0.62f, h * 0.85f); lineTo(0f, h * 0.85f); lineTo(w * 0.38f, h / 2f); close()
      }
      ShapeKind.SPEECH_BUBBLE -> Path().apply {
        val bodyH = h * 0.78f
        val r = max(min(w, bodyH) * 0.16f, shape.cornerRadiusDp * 2f).coerceAtMost(min(w, bodyH) / 2f)
        addRoundRect(RectF(0f, 0f, w, bodyH), r, r, Path.Direction.CW)
        moveTo(w * 0.22f, bodyH - 2f); lineTo(w * 0.14f, h); lineTo(w * 0.38f, bodyH - 2f); close()
      }
    }
  }

  private fun Paint.applyBlendMode(mode: ElementBlendMode): Paint = apply {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      blendMode =
        when (mode) {
          ElementBlendMode.NORMAL -> android.graphics.BlendMode.SRC_OVER
          ElementBlendMode.DARKEN -> android.graphics.BlendMode.DARKEN
          ElementBlendMode.MULTIPLY -> android.graphics.BlendMode.MULTIPLY
          ElementBlendMode.COLOR_BURN -> android.graphics.BlendMode.COLOR_BURN
          ElementBlendMode.LIGHTEN -> android.graphics.BlendMode.LIGHTEN
          ElementBlendMode.SCREEN -> android.graphics.BlendMode.SCREEN
          ElementBlendMode.COLOR_DODGE -> android.graphics.BlendMode.COLOR_DODGE
          ElementBlendMode.OVERLAY -> android.graphics.BlendMode.OVERLAY
          ElementBlendMode.SOFT_LIGHT -> android.graphics.BlendMode.SOFT_LIGHT
          ElementBlendMode.HARD_LIGHT -> android.graphics.BlendMode.HARD_LIGHT
          ElementBlendMode.DIFFERENCE -> android.graphics.BlendMode.DIFFERENCE
          ElementBlendMode.EXCLUSION -> android.graphics.BlendMode.EXCLUSION
          ElementBlendMode.HUE -> android.graphics.BlendMode.HUE
          ElementBlendMode.SATURATION -> android.graphics.BlendMode.SATURATION
          ElementBlendMode.COLOR -> android.graphics.BlendMode.COLOR
          ElementBlendMode.LUMINOSITY -> android.graphics.BlendMode.LUMINOSITY
        }
    } else {
      val pd =
        when (mode) {
          ElementBlendMode.DARKEN -> PorterDuff.Mode.DARKEN
          ElementBlendMode.MULTIPLY -> PorterDuff.Mode.MULTIPLY
          ElementBlendMode.LIGHTEN -> PorterDuff.Mode.LIGHTEN
          ElementBlendMode.SCREEN -> PorterDuff.Mode.SCREEN
          ElementBlendMode.OVERLAY -> PorterDuff.Mode.OVERLAY
          else -> PorterDuff.Mode.SRC_OVER
        }
      xfermode = PorterDuffXfermode(pd)
    }
  }

  private fun ElementBlendMode.toCssMixBlendMode(): String =
    when (this) {
      ElementBlendMode.NORMAL -> "normal"
      ElementBlendMode.DARKEN -> "darken"
      ElementBlendMode.MULTIPLY -> "multiply"
      ElementBlendMode.COLOR_BURN -> "color-burn"
      ElementBlendMode.LIGHTEN -> "lighten"
      ElementBlendMode.SCREEN -> "screen"
      ElementBlendMode.COLOR_DODGE -> "color-dodge"
      ElementBlendMode.OVERLAY -> "overlay"
      ElementBlendMode.SOFT_LIGHT -> "soft-light"
      ElementBlendMode.HARD_LIGHT -> "hard-light"
      ElementBlendMode.DIFFERENCE -> "difference"
      ElementBlendMode.EXCLUSION -> "exclusion"
      ElementBlendMode.HUE -> "hue"
      ElementBlendMode.SATURATION -> "saturation"
      ElementBlendMode.COLOR -> "color"
      ElementBlendMode.LUMINOSITY -> "luminosity"
    }

  private fun buildStarPath(w: Float, h: Float, points: Int, innerRatio: Float = 0.42f): Path {
    val cx = w / 2f
    val cy = h / 2f
    val outerRx = w / 2f
    val outerRy = h / 2f
    val innerRx = outerRx * innerRatio
    val innerRy = outerRy * innerRatio
    val path = Path()
    for (i in 0 until points * 2) {
      val angle = -PI / 2.0 + i * PI / points
      val rx = if (i % 2 == 0) outerRx else innerRx
      val ry = if (i % 2 == 0) outerRy else innerRy
      val px = cx + (rx * cos(angle)).toFloat()
      val py = cy + (ry * sin(angle)).toFloat()
      if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
  }

  private fun buildPolygonPath(w: Float, h: Float, sides: Int): Path {
    val cx = w / 2f
    val cy = h / 2f
    val rx = w / 2f
    val ry = h / 2f
    val path = Path()
    for (i in 0 until sides) {
      val angle = -PI / 2.0 + i * 2.0 * PI / sides
      val px = cx + (rx * cos(angle)).toFloat()
      val py = cy + (ry * sin(angle)).toFloat()
      if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
  }

  private fun buildSvgVectorPath(
    nodes: List<VectorAnchorNode>,
    isClosed: Boolean,
    w: Float,
    h: Float,
  ): String {
    if (nodes.isEmpty()) return ""
    val sb = StringBuilder()
    val first = nodes.first()
    sb.append("M${first.xFraction * w} ${first.yFraction * h}")
    val segCount = if (isClosed && nodes.size >= 2) nodes.size else nodes.size - 1
    for (i in 0 until segCount) {
      val p0 = nodes[i]
      val p1 = nodes[(i + 1) % nodes.size]
      val x1 = p1.xFraction * w
      val y1 = p1.yFraction * h
      val hasHandles =
        p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
      if (hasHandles) {
        sb.append(
          " C${(p0.xFraction + p0.handleOutDx) * w} ${(p0.yFraction + p0.handleOutDy) * h}, " +
            "${(p1.xFraction + p1.handleInDx) * w} ${(p1.yFraction + p1.handleInDy) * h}, $x1 $y1"
        )
      } else {
        sb.append(" L$x1 $y1")
      }
    }
    if (isClosed && nodes.size >= 3) sb.append(" Z")
    return sb.toString()
  }

  private fun drawVectorPath(canvas: Canvas, pathEl: VectorPathElement) {
    val compoundD = pathEl.compoundSvgPath
    if (pathEl.nodes.isEmpty() && compoundD.isNullOrBlank()) return
    val w = pathEl.width
    val h = pathEl.height
    val path =
      if (!compoundD.isNullOrBlank()) {
        val raw = VectorIconPathCache.androidPathFor(compoundD)
        val matrix = android.graphics.Matrix().apply { setScale(w / 1000f, h / 1000f) }
        Path(raw).apply {
          transform(matrix)
          fillType = Path.FillType.EVEN_ODD
        }
      } else {
        Path().apply {
          val first = pathEl.nodes.first()
          moveTo(first.xFraction * w, first.yFraction * h)
          val segCount = if (pathEl.isClosed && pathEl.nodes.size >= 2) pathEl.nodes.size else pathEl.nodes.size - 1
          for (i in 0 until segCount) {
            val p0 = pathEl.nodes[i]
            val p1 = pathEl.nodes[(i + 1) % pathEl.nodes.size]
            val x1 = p1.xFraction * w
            val y1 = p1.yFraction * h
            val hasHandles =
              p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
            if (hasHandles) {
              cubicTo(
                (p0.xFraction + p0.handleOutDx) * w,
                (p0.yFraction + p0.handleOutDy) * h,
                (p1.xFraction + p1.handleInDx) * w,
                (p1.yFraction + p1.handleInDy) * h,
                x1,
                y1,
              )
            } else {
              lineTo(x1, y1)
            }
          }
          if (pathEl.isClosed && pathEl.nodes.size >= 3) close()
        }
      }

    val alphaInt = (pathEl.opacity * 255).toInt().coerceIn(0, 255)
    val fillHex = pathEl.fillColorHex
    if (pathEl.isClosed && !fillHex.isNullOrBlank()) {
      val baseFill = safeParseColorInt(fillHex, 0xFF4F46E5.toInt())
      val fillPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          color = baseFill
          alpha = alphaInt
          shader =
            buildExportGradientShader(
              baseHex = fillHex,
              endHex = pathEl.gradientHexEnd,
              stopsHex = pathEl.gradientStopsHex,
              angleDeg = pathEl.gradientAngleDeg,
              isRadial = pathEl.isRadialGradient,
              w = w,
              h = h,
              fallback = baseFill,
            )
        }
      canvas.drawPath(path, fillPaint)
    }

    if (pathEl.strokeWidthDp > 0f || !pathEl.isClosed || fillHex.isNullOrBlank()) {
      val dashEffect =
        when (pathEl.strokeStyle) {
          StrokeStyle.SOLID -> null
          StrokeStyle.DASHED -> DashPathEffect(floatArrayOf(22f, 14f), 0f)
          StrokeStyle.DOTTED -> DashPathEffect(floatArrayOf(6f, 12f), 0f)
        }
      val strokePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = (pathEl.strokeWidthDp * 2f).coerceAtLeast(2f)
          strokeCap = Paint.Cap.ROUND
          strokeJoin = Paint.Join.ROUND
          color = safeParseColorInt(pathEl.strokeColorHex, android.graphics.Color.BLACK)
          alpha = alphaInt
          pathEffect = dashEffect
        }
      canvas.drawPath(path, strokePaint)
    }
  }

  private fun buildExportGradientShader(
    baseHex: String,
    endHex: String?,
    stopsHex: List<String>,
    angleDeg: Float,
    isRadial: Boolean,
    w: Float,
    h: Float,
    fallback: Int,
  ): Shader? {
    val colorInts =
      when {
        stopsHex.size >= 2 -> stopsHex.map { safeParseColorInt(it, fallback) }.toIntArray()
        !endHex.isNullOrBlank() -> intArrayOf(safeParseColorInt(baseHex, fallback), safeParseColorInt(endHex, fallback))
        else -> return null
      }
    if (isRadial) {
      return RadialGradient(
        w / 2f,
        h / 2f,
        max(w, h).coerceAtLeast(1f) * 0.65f,
        colorInts,
        null,
        Shader.TileMode.CLAMP,
      )
    }
    val rad = angleDeg * (PI / 180.0)
    val dx = cos(rad).toFloat()
    val dy = sin(rad).toFloat()
    val cx = w / 2f
    val cy = h / 2f
    return LinearGradient(
      cx - dx * cx,
      cy - dy * cy,
      cx + dx * cx,
      cy + dy * cy,
      colorInts,
      null,
      Shader.TileMode.CLAMP,
    )
  }

  private fun safeParseColorInt(hex: String, fallback: Int): Int {
    return try {
      val normalized = if (hex.startsWith("#")) hex else "#$hex"
      normalized.toColorInt()
    } catch (_: Exception) {
      fallback
    }
  }
}

/**
 * Minimal pure-Kotlin GIF89a animated encoder with 216-web-safe + grayscale 256-color palette.
 */
private class SimpleGifEncoder(
  private val width: Int,
  private val height: Int,
  private val delayCs: Int = 20,
) {
  private val palette = IntArray(256)

  init {
    var idx = 0
    for (r in 0..5) {
      for (g in 0..5) {
        for (b in 0..5) {
          palette[idx++] = (r * 51 shl 16) or (g * 51 shl 8) or (b * 51)
        }
      }
    }
    while (idx < 256) {
      val v = (idx - 216) * 6
      palette[idx++] = (v shl 16) or (v shl 8) or v
    }
  }

  fun encode(frames: List<Bitmap>, out: OutputStream) {
    out.write("GIF89a".toByteArray(Charsets.US_ASCII))
    writeShort(out, width)
    writeShort(out, height)
    out.write(0xF7) // Global Color Table flag + 8-bit palette (256 entries)
    out.write(0)
    out.write(0)
    for (c in palette) {
      out.write((c shr 16) and 0xFF)
      out.write((c shr 8) and 0xFF)
      out.write(c and 0xFF)
    }
    // Netscape loop block
    out.write(0x21)
    out.write(0xFF)
    out.write(11)
    out.write("NETSCAPE2.0".toByteArray(Charsets.US_ASCII))
    out.write(3)
    out.write(1)
    writeShort(out, 0)
    out.write(0)

    val pixels = IntArray(width * height)
    for (bmp in frames) {
      bmp.getPixels(pixels, 0, width, 0, 0, width, height)
      // Graphic Control Extension
      out.write(0x21)
      out.write(0xF9)
      out.write(4)
      out.write(0)
      writeShort(out, delayCs)
      out.write(0)
      out.write(0)
      // Image Descriptor
      out.write(0x2C)
      writeShort(out, 0)
      writeShort(out, 0)
      writeShort(out, width)
      writeShort(out, height)
      out.write(0)
      // Image Data using 9-bit Clear+Index+EOI bit-packed LZW stream
      out.write(8) // LZW min code size
      writePackedIndices(out, pixels)
      out.write(0) // Block terminator
    }
    out.write(0x3B) // GIF Trailer
  }

  private fun writePackedIndices(out: OutputStream, pixels: IntArray) {
    val bytes = ByteArrayOutputStream()
    var bitBuf = 0
    var bitCount = 0
    fun emit9(code: Int) {
      bitBuf = bitBuf or (code shl bitCount)
      bitCount += 9
      while (bitCount >= 8) {
        bytes.write(bitBuf and 0xFF)
        bitBuf = bitBuf ushr 8
        bitCount -= 8
      }
    }
    emit9(256) // Clear
    pixels.forEachIndexed { idx, argb ->
      val r = ((argb shr 16) and 0xFF) * 5 / 255
      val g = ((argb shr 8) and 0xFF) * 5 / 255
      val b = (argb and 0xFF) * 5 / 255
      val colorIdx = (r * 36 + g * 6 + b).coerceIn(0, 215)
      emit9(colorIdx)
      if ((idx + 1) % 240 == 0) emit9(256)
    }
    emit9(257) // EOI
    if (bitCount > 0) bytes.write(bitBuf and 0xFF)
    val all = bytes.toByteArray()
    var offset = 0
    while (offset < all.size) {
      val count = min(255, all.size - offset)
      out.write(count)
      out.write(all, offset, count)
      offset += count
    }
  }

  private fun writeShort(out: OutputStream, v: Int) {
    out.write(v and 0xFF)
    out.write((v ushr 8) and 0xFF)
  }
}
