package com.wangping.red_wangping.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * MD5 hashing helper. Returns lowercase hex.
 */
public final class MD5Util {

    private MD5Util() {
    }

    public static String md5(String s) {
        if (s == null) {
            s = "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(32);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5 not supported", e);
        }
    }
}