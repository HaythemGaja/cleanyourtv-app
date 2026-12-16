package tv.cleanyour.ui.design.component

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tv.cleanyour.ui.design.R
import tv.cleanyour.ui.design.theme.CytTheme

// The system photo picker, which the app opens (Android 13 and later, and 11 and 12 with the
// picker module; the document picker before that; no Play services backport). Neither needs a
// storage or media permission. `pick` hands the chosen photo to `onPicked`, or nothing when the
// person backs out.
fun interface PhotoPicker { fun pick(onPicked: (Uri) -> Unit) }

// "Your photo": the picked photo in a 16:9 frame to pinch and drag, with the look's clock, buttons
// and dock drawn faintly over it (so faces stay clear of them) and the dim, live. "Use this crop"
// makes the TV's JPEG (OwnPhoto) and hands it on; nothing reaches the TV until the caller sends it
// (the Look sheet's "Put it on the TV", or Setup when it runs). `after`: the line under the button
// that says when it goes to the TV, in the caller's words (null: the Look sheet's).
@Composable
fun PhotoCropDialog(uri: Uri, outline: TvLook?, startDim: Int, onDone: (ByteArray, Int) -> Unit, onCancel: () -> Unit, after: String? = null) {
    val context = LocalContext.current
    var photo by remember(uri) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(uri) { mutableStateOf(false) }
    LaunchedEffect(uri) {
        val b = withContext(Dispatchers.IO) { OwnPhoto.decode(context.contentResolver, uri) }
        if (b == null) failed = true else photo = b
    }
    val scope = rememberCoroutineScope()
    Dialog(onCancel, DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(CytTheme.colors.bg).verticalScroll(rememberScrollState()).padding(20.dp)) {
            val p = photo
            when {
                failed -> {
                    CropCancel(onCancel)
                    SheetHeader(stringResource(R.string.cyt_photo_title))
                    LookBody(stringResource(R.string.cyt_photo_unreadable), Modifier.padding(top = 12.dp))
                }
                p != null -> {
                    val image = remember(p) { p.asImageBitmap() }
                    var tooBig by remember { mutableStateOf(false) }
                    PhotoCropContent(image, outline, startDim, if (tooBig) stringResource(R.string.cyt_photo_too_big) else null, onUse = { zoom, panX, panY, dim ->
                        scope.launch {
                            val bytes = withContext(Dispatchers.Default) { OwnPhoto.make(p, OwnPhoto.crop(p.width, p.height, zoom, panX, panY)) }
                            if (bytes == null) tooBig = true else onDone(bytes, dim)
                        }
                    }, onCancel = onCancel, after = after)
                }
                else -> {
                    CropCancel(onCancel)
                    SheetHeader(stringResource(R.string.cyt_photo_title))
                }
            }
        }
    }
}

// The frame, the dim slider and the buttons; `problem` is a line to show when the photo could not
// be made. Zoom 1 to 4 over the cover crop, pan as fractions of the room the zoom leaves.
@Composable
fun PhotoCropContent(
    photo: ImageBitmap,
    outline: TvLook?,
    startDim: Int,
    problem: String?,
    onUse: (zoom: Float, panX: Float, panY: Float, dim: Int) -> Unit,
    onCancel: () -> Unit,
    after: String? = null,
) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var dim by remember { mutableIntStateOf(startDim.coerceIn(0, 60)) }
    CropCancel(onCancel)
    SheetHeader(stringResource(R.string.cyt_photo_title), subtitle = stringResource(R.string.cyt_photo_body))
    val frameDescription = stringResource(R.string.cyt_photo_frame_cd)
    // The non-touch path to the same crop: TalkBack actions and arrow/+/- keys move and zoom exactly
    // as pinch and drag do. An arrow at the edge of the pan room is not consumed, so D-pad focus can
    // still leave the frame; the frame shows an accent border while it holds focus.
    fun zoomBy(factor: Float) { zoom = (zoom * factor).coerceIn(1f, 4f) }
    fun panByKey(dx: Float, dy: Float): Boolean {
        // As in the gesture below, an axis with no room at this zoom does not move (and does not
        // consume the key, so focus can leave the frame).
        val room = OwnPhoto.crop(photo.width, photo.height, zoom, 0f, 0f)
        val nextX = if (photo.width - room.width() > 0) (panX + dx).coerceIn(-1f, 1f) else panX
        val nextY = if (photo.height - room.height() > 0) (panY + dy).coerceIn(-1f, 1f) else panY
        if (nextX == panX && nextY == panY) return false
        panX = nextX; panY = nextY
        return true
    }
    val cropActions = listOf(
        CustomAccessibilityAction(stringResource(R.string.cyt_photo_zoom_in)) { zoomBy(CROP_ZOOM_STEP); true },
        CustomAccessibilityAction(stringResource(R.string.cyt_photo_zoom_out)) { zoomBy(1f / CROP_ZOOM_STEP); true },
        CustomAccessibilityAction(stringResource(R.string.cyt_photo_pan_left)) { panByKey(-CROP_PAN_STEP, 0f); true },
        CustomAccessibilityAction(stringResource(R.string.cyt_photo_pan_right)) { panByKey(CROP_PAN_STEP, 0f); true },
        CustomAccessibilityAction(stringResource(R.string.cyt_photo_pan_up)) { panByKey(0f, -CROP_PAN_STEP); true },
        CustomAccessibilityAction(stringResource(R.string.cyt_photo_pan_down)) { panByKey(0f, CROP_PAN_STEP); true },
    )
    val frameFocus = remember { MutableInteractionSource() }
    val frameFocused by frameFocus.collectIsFocusedAsState()
    BoxWithConstraints(
        Modifier.padding(top = 16.dp).fillMaxWidth().aspectRatio(16f / 9f).clip(CytTheme.shapes.medium).background(Color.Black)
            .border(if (frameFocused) 2.dp else 0.dp, CytTheme.colors.accent, CytTheme.shapes.medium)
            .focusable(interactionSource = frameFocus)
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionLeft -> panByKey(-CROP_PAN_STEP, 0f)
                    Key.DirectionRight -> panByKey(CROP_PAN_STEP, 0f)
                    Key.DirectionUp -> panByKey(0f, -CROP_PAN_STEP)
                    Key.DirectionDown -> panByKey(0f, CROP_PAN_STEP)
                    Key.Plus, Key.PageUp, Key.ChannelUp -> { zoomBy(CROP_ZOOM_STEP); true }
                    Key.Minus, Key.PageDown, Key.ChannelDown -> { zoomBy(1f / CROP_ZOOM_STEP); true }
                    else -> false
                }
            }
            .semantics { contentDescription = frameDescription; customActions = cropActions },
    ) {
        val frameW = constraints.maxWidth.toFloat()
        Canvas(
            Modifier.fillMaxSize().pointerInput(photo) {
                detectTransformGestures { _, pan, z, _ ->
                    zoom = (zoom * z).coerceIn(1f, 4f)
                    val r = OwnPhoto.crop(photo.width, photo.height, zoom, 0f, 0f)
                    val k = frameW / r.width().coerceAtLeast(1)   // frame px per photo px
                    val roomX = (photo.width - r.width()) / 2f
                    val roomY = (photo.height - r.height()) / 2f
                    if (roomX > 0f) panX = (panX - pan.x / k / roomX).coerceIn(-1f, 1f)
                    if (roomY > 0f) panY = (panY - pan.y / k / roomY).coerceIn(-1f, 1f)
                }
            },
        ) {
            val r = OwnPhoto.crop(photo.width, photo.height, zoom, panX, panY)
            drawImage(photo, IntOffset(r.left, r.top), IntSize(r.width(), r.height()), dstSize = IntSize(size.width.toInt(), size.height.toInt()))
        }
        // Where the look puts the clock, the buttons and the dock, and the dim, over the photo. The
        // overlay (toTvLook with crop) draws the style's glow and Spotlight's shade at full strength,
        // so faces can be kept clear of them, and the chrome faintly.
        if (outline != null) {
            TvPreview(outline.copy(background = Color.Transparent, picture = null, dim = dim, sky = 0), "")
        }
    }
    val dimLine = lookMsg(R.string.cyt_photo_dim, "dim" to dim)
    LookBody(dimLine, Modifier.padding(top = 16.dp, start = 4.dp))
    CytSlider(dim, { dim = it }, 0..60, 10, stringResource(R.string.cyt_photo_dim_cd), lookMsg(R.string.cyt_look_percent_cd, "value" to dim))
    problem?.let { LookBody(it, Modifier.padding(top = 8.dp, start = 4.dp), color = CytTheme.colors.warning) }
    PrimaryButton(stringResource(R.string.cyt_photo_use), { onUse(zoom, panX, panY, dim) }, Modifier.padding(top = 16.dp), guardObscured = false)
    LookBody(after ?: stringResource(R.string.cyt_photo_after), Modifier.padding(top = 12.dp, start = 4.dp, end = 4.dp))
}

// One TalkBack/key step of the non-touch crop: zoom by a quarter, pan by a fifth of the room.
private const val CROP_ZOOM_STEP = 1.25f
private const val CROP_PAN_STEP = 0.2f

// Cancel at the top start of the crop (spec 11.6), where a way out is looked for first.
@Composable
private fun CropCancel(onCancel: () -> Unit) {
    Box(Modifier.fillMaxWidth()) { TertiaryButton(stringResource(R.string.cyt_cancel), onCancel, Modifier.align(Alignment.CenterStart), quiet = true) }
}
