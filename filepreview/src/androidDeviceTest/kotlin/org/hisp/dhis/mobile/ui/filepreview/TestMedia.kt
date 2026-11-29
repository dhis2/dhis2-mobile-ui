package org.hisp.dhis.mobile.ui.filepreview

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

/** Encodes small MP4 videos and M4A audios on the device, so tests need no binary fixtures. */
internal object TestMedia {
    /** H.264 video of moving colour bands. */
    fun writeVideo(
        file: File,
        width: Int = 320,
        height: Int = 240,
        frames: Int = 30,
        fps: Int = 15,
    ) {
        val format =
            MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
                setInteger(MediaFormat.KEY_BIT_RATE, 800_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }
        encode(format, file, frames) { codec, inputIndex, frame ->
            val image = checkNotNull(codec.getInputImage(inputIndex))
            val (yPlane, uPlane, vPlane) = image.planes
            for (y in 0 until height) {
                for (x in 0 until width) {
                    val luma = 60 + ((x + frame * 8) / 20 % 2) * 120 + y * 40 / height
                    yPlane.buffer.put(y * yPlane.rowStride + x * yPlane.pixelStride, luma.toByte())
                }
            }
            for (y in 0 until height / 2) {
                for (x in 0 until width / 2) {
                    uPlane.buffer.put(y * uPlane.rowStride + x * uPlane.pixelStride, (100 + frame * 2).toByte())
                    vPlane.buffer.put(y * vPlane.rowStride + x * vPlane.pixelStride, (160 - frame).toByte())
                }
            }
            codec.queueInputBuffer(inputIndex, 0, width * height * 3 / 2, frame * 1_000_000L / fps, 0)
        }
    }

    /** AAC audio of a slowly rising tone. */
    fun writeAudio(
        file: File,
        seconds: Int = 2,
        sampleRate: Int = 44_100,
    ) {
        val format =
            MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 64_000)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, SAMPLES_PER_BUFFER * 2)
            }
        val buffers = seconds * sampleRate / SAMPLES_PER_BUFFER
        encode(format, file, buffers) { codec, inputIndex, index ->
            val buffer = checkNotNull(codec.getInputBuffer(inputIndex)).order(ByteOrder.LITTLE_ENDIAN)
            buffer.clear()
            repeat(SAMPLES_PER_BUFFER) { offset ->
                val t = (index * SAMPLES_PER_BUFFER + offset).toDouble() / sampleRate
                val frequency = 330.0 + 40.0 * t
                buffer.putShort((sin(2 * PI * frequency * t) * 6_000).toInt().toShort())
            }
            codec.queueInputBuffer(inputIndex, 0, SAMPLES_PER_BUFFER * 2, index * SAMPLES_PER_BUFFER * 1_000_000L / sampleRate, 0)
        }
    }

    private const val SAMPLES_PER_BUFFER = 1024
    private const val TIMEOUT_US = 10_000L

    private fun encode(
        format: MediaFormat,
        file: File,
        inputs: Int,
        queueInput: (codec: MediaCodec, inputIndex: Int, index: Int) -> Unit,
    ) {
        val codec = MediaCodec.createEncoderByType(checkNotNull(format.getString(MediaFormat.KEY_MIME)))
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()
        val muxer = MediaMuxer(file.path, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var track = -1
        var queued = 0
        var inputDone = false
        val info = MediaCodec.BufferInfo()
        try {
            while (true) {
                if (!inputDone) {
                    val inputIndex = codec.dequeueInputBuffer(TIMEOUT_US)
                    if (inputIndex >= 0) {
                        if (queued < inputs) {
                            queueInput(codec, inputIndex, queued++)
                        } else {
                            codec.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        }
                    }
                }
                val outputIndex = codec.dequeueOutputBuffer(info, TIMEOUT_US)
                if (outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    track = muxer.addTrack(codec.outputFormat)
                    muxer.start()
                } else if (outputIndex >= 0) {
                    val output = checkNotNull(codec.getOutputBuffer(outputIndex))
                    val isConfig = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
                    if (!isConfig && info.size > 0 && track >= 0) {
                        output.position(info.offset)
                        output.limit(info.offset + info.size)
                        muxer.writeSampleData(track, output, info)
                    }
                    codec.releaseOutputBuffer(outputIndex, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                }
            }
        } finally {
            codec.stop()
            codec.release()
            if (track >= 0) muxer.stop()
            muxer.release()
        }
    }
}
