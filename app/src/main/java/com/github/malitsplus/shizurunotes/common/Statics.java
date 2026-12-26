package com.github.malitsplus.shizurunotes.common;

public class Statics {
    //  API URL
    public static final String API_URL_ABROAD = "https://storage.googleapis.com/storage.herdatasam.me/pcrn/jp";
    public static final String API_URL = "https://storage.googleapis.com/storage.herdatasam.me/pcrn/kr";
    public static final String IMAGE_URL = "https://storage.googleapis.com/storage.herdatasam.me/pcrn/jp";
    //  JP database
    public static final String DB_FILE_NAME_COMPRESSED_JP = "redive_jp.db.br";
    public static final String DB_FILE_NAME_JP = "redive_jp.db";
    public static final String LATEST_VERSION_URL_JP = API_URL_ABROAD + "/last_version_jp.json";
    public static final String DB_FILE_URL_JP = API_URL_ABROAD + "/db/" + DB_FILE_NAME_COMPRESSED_JP;
    //  KR database
    public static final String DB_FILE_NAME_COMPRESSED_KR = "redive_kr.db.br";
    public static final String DB_FILE_NAME_KR = "redive_kr.db";
    public static final String LATEST_VERSION_URL_KR = API_URL + "/last_version_kr.json";
    public static final String DB_FILE_URL_KR = API_URL + "/db/" + DB_FILE_NAME_COMPRESSED_KR;
    //  Custom database
    public static final String DB_FILE_NAME_COMPRESSED_CUSTOM = "redive_custom.db.br";
    public static final String DB_FILE_NAME_CUSTOM = "redive_custom.db";

    //  CN database
    //public static final String DB_FILE_NAME_COMPRESSED_CN = "redive_cn.db.br";
    //public static final String DB_FILE_NAME_CN = "redive_cn.db";
    //public static final String LATEST_VERSION_URL_CN = API_URL_ABROAD + "/last_version_cn.json";
    //public static final String DB_FILE_URL_CN = API_URL_ABROAD + "/db/" + DB_FILE_NAME_COMPRESSED_CN;
    public static final String LATEST_VERSION_URL_CUSTOM = API_URL + "/last_version_kr.json";
    public static final String DB_FILE_URL_CUSTOM = API_URL + "/db/" + DB_FILE_NAME_COMPRESSED_KR;
    //  Resource URL
    public static final String ICON_URL = IMAGE_URL + "/icon/unit/%d.webp";
    public static final String SHADOW_ICON_URL = IMAGE_URL + "/icon/unit_shadow/%d.webp";
    //public static final String CONTENTS_MAX_URL_KR = API_URL + "/contents_max_kr.json";
    public static final String SKILL_ICON_URL = IMAGE_URL + "/icon/skill/%d.webp";
    public static final String FULL_IMAGE_URL = IMAGE_URL + "/card/full/%d.webp";
    public static final String EQUIPMENT_ICON_URL = IMAGE_URL + "/icon/equipment/%d.webp";
    public static final String EX_EQUIPMENT_ICON_URL = IMAGE_URL + "/icon/ex_equipment/%d.webp";
    private static final String ITEM_ICON_URL = IMAGE_URL + "/icon/item/%d.webp";
    public static final String TALENT_SKILL_ICON_URL = IMAGE_URL + "/icon/talent_skill/%d.webp";
    public static final String TEAM_SKILL_ICON_URL = IMAGE_URL + "/icon/team_skill/%d.webp";
    //public static final String CONTENTS_MAX_URL_CUSTOM = API_URL + "/contents_max_kr.json";
    public static final String CARAVAN_TREASURE_URL = IMAGE_URL + "/icon/caravan_treasure/%d.webp";
    public static final String CARAVAN_DISH_URL = IMAGE_URL + "/icon/caravan_dish/%d.webp";
    public static final String CARAVAN_CELL_ICON_URL = IMAGE_URL + "/icon/caravan_cell/cell_caravan_icon_%s.webp";
    public static final String CARAVAN_CELL_BASE_URL = IMAGE_URL + "/icon/caravan_cell/cell_caravan_base_%s.webp";
    public static final String LABYRINTH_ENHANCE_URL = IMAGE_URL + "/icon/labyrinth_enhance/%d.webp";
    public static final String LABYRINTH_RELIC_URL = IMAGE_URL + "/icon/labyrinth_relic/%d.webp";
    public static final String EVENT_BANNER_URL = IMAGE_URL + "/event/%d.webp";
    public static final String SRT_PANEL_URL = IMAGE_URL + "/icon/srt/%d.webp";
    public static final String UNKNOWN_ICON = IMAGE_URL + "/icon/equipment/999999.webp";
    //  App URL
    public static final String APP_RAW = "https://raw.githubusercontent.com/HerDataSam/KasumiNotes/master";
    public static final String APP_UPDATE_LOG = APP_RAW + "/update_log.json";
    public static final String APP_PACKAGE = "https://github.com/HerDataSam/KasumiNotes/releases/latest/download/kasuminotes-release.apk";
    public static final String APK_NAME = "kasuminotes-release.apk";
    //  database string for use
    public static String DB_FILE_NAME_COMPRESSED = "redive_kr.db.br";
    public static String DB_FILE_NAME = "redive_kr.db";
    public static String LATEST_VERSION_URL = API_URL + "/last_version_kr.json";
    public static String DB_FILE_URL = API_URL + "/db/" + DB_FILE_NAME_COMPRESSED;
    //public static String CONTENTS_MAX_URL = API_URL + "/contents_max_kr.json";
    public static String PREFAB_FILE_NAME = "prefabs.zip";
    public static String PREFAB_FILE_URL = API_URL_ABROAD + "/db/" + PREFAB_FILE_NAME;

    /***
     * The game uses the same picture for both kinds of jewels and for the caravan coins of all seasons
     */
    public static String itemIconUrl(int itemId) {
        int iconId = itemId;
        if (itemId == 91002) iconId = 91001;
        else if (itemId > 96001 && itemId < 96100) iconId = 96001;
        return String.format(java.util.Locale.US, ITEM_ICON_URL, iconId);
    }
}
