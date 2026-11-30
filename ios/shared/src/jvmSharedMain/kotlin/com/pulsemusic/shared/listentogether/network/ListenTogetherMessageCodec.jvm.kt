package com.pulsemusic.shared.listentogether.network

import com.pulsemusic.listentogether.codec.MessageCodec

internal actual fun createListenTogetherMessageCodec(): ListenTogetherMessageCodec = MessageCodec()
