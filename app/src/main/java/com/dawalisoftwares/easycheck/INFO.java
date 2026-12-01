package com.dawalisoftwares.easycheck;

public class INFO {
    public static final int VIEW_TYPE_AD = 1;
    public static final int VIEW_TYPE_USSD = 2;
    public static final int VIEW_TYPE_ACTION = 55;
    public static final int NETWORK_AIRTEL = 0;
    public static final int NETWORK_MTN = 1;
    public static final int NETWORK_MOBILE = 2;
    public static final int NETWORK_GLO = 3;
    public static final int CAMERA_REQUEST_CODE = 89;
    public static final String CHECK_AIRTIME_BALANCE = "Check Airtime Balance";
    public static final String TABLE_NAME_EASY_CHECK_ITEM = "easy_check_item";
    public static final String TABLE_NAME_QUICK_ACTION = "quick_actions";
    public static final String CHECK_DATA_BALANCE = "Check Data Balance";
    public static final String CHECK_PHONE_NUMBER = "Check Phone Number";
    public static final String PRIVATE_NUMBER = "Private Number";
    public static final String CHECK_TARIFF_PLAN = "Check Tariff Plan";
    public static final String TRANSFER_AIRTIME = "Transfer Airtime";
    public static final String TRANSFER_DATA = "Transfer Data";
    public static final String NETWORK_LOOKUP = "Network Lookup";
    public static final String BANK_SERVICE = "Bank Service";
    public static final String BUY_DATA = "Buy Data";
    public static final String LOAD_AIRTIME = "Load Airtime";
    public static final String BORROW_AIRTIME = "Borrow Airtime";
    public static final String BORROW_DATA = "Borrow Data";
    public static final String CANCEL_AUTO_RENEW = "Cancel Auto Renew";
    public static final String CALL_CUSTOMER_CARE = "Call Customer Care";
    public static final String SELF_SERVICE = "Self Service";
    public static final String LOAD_AIRTIME_FROM_BANK = "Load Airtime From Bank";
    public static final String CHECK_NIN = "National Identity Number";
    public static final String NETWORK_NAME_AIRTEL = "AIRTEL";
    public static final String NETWORK_NAME_MTN = "MTN";
    public static final String NETWORK_NAME_GLO = "GLO";
    public static final String NETWORK_NAME_MOBILE = "9MOBILE";
    public static final String BEE = "Bee";
    public static final String USSD_CODES = "Codes";
    public static final String SCAN_CARD = "Recharge";
    public static final String ABOUT = "About";
    public static final String AD_PREF = "AD_FREFS";
    public static final int READ_PHONE_STATE_REQUEST = 3;
    public static final int READ_PHONE_STATE_CALL_PHONE_REQUEST = 93;
    public static final int READ_CONTACT_REQUEST = 973;

    public static android.app.Activity getActivity(android.content.Context context) {
        android.content.Context ctx = context;
        while (ctx instanceof android.content.ContextWrapper) {
            if (ctx instanceof android.app.Activity) {
                return (android.app.Activity) ctx;
            }
            ctx = ((android.content.ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    public static boolean isActivityValid(android.content.Context context) {
        android.app.Activity activity = getActivity(context);
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }
}
