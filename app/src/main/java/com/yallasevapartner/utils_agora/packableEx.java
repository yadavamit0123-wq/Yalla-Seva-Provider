package com.yallasevapartner.utils_agora;

interface PackableEx extends Packable {
    void unmarshal(ByteBuf in);
}