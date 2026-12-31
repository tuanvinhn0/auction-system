package com.auction.util;

import java.nio.file.Path;

public final class AppConstant {

    // ================= FILE PATH =================
    public static final Path USER_FILE =
        Path.of(System.getProperty("user.home"), "data", "users.dat");
    public static final Path ITEM_FILE =
        Path.of(System.getProperty("user.home"), "data", "items.dat");

    public static final Path AUCTION_FILE =
        Path.of(System.getProperty("user.home"), "data", "auctions.dat");

    // ================= VALIDATION =================
    public static final int USERNAME_MIN_LENGTH = 3;
    public static final int PASSWORD_MIN_LENGTH = 6;

    public static final double MIN_PRICE = 0.0;
    public static final double MIN_BID_AMOUNT = 0.0;

    // ================= ERROR MESSAGE =================
    public static final String ERR_USER_NULL = "User cannot be null";
    public static final String ERR_USERNAME_EMPTY = "Username is empty";
    public static final String ERR_PASSWORD_INVALID = "Invalid password";
    public static final String ERR_EMAIL_INVALID = "Invalid email";

    public static final String ERR_ITEM_NULL = "Invalid item";
    public static final String ERR_ITEM_NAME_EMPTY = "Item name is empty";
    public static final String ERR_ITEM_PRICE_INVALID = "Invalid price";

    public static final String ERR_BID_NULL = "Invalid bid";
    public static final String ERR_BID_AMOUNT_INVALID = "Invalid bid amount";

    public static final String ERR_AUCTION_NULL = "Invalid auction";
    public static final String ERR_AUCTION_TIME_INVALID = "Invalid auction time";

    // ================= STATUS =================
    public static final boolean AUCTION_ACTIVE = true;
    public static final boolean AUCTION_INACTIVE = false;

    // ================= SERVER =================
    public static final int SERVER_PORT = 3080;

    // ================= PRIVATE CONSTRUCTOR =================
    private AppConstant() {
        // Prevent instantiation
    }

    // ================= ANTI_SNIPING =================
    public static final long ANTI_SNIPING_THRESHOLD_SECONDS = 120;
    public static final long ANTI_SNIPING_EXTENSION_SECONDS = 120;
}