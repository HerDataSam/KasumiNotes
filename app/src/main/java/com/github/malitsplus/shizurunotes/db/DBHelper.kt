package com.github.malitsplus.shizurunotes.db

import android.annotation.SuppressLint
import android.app.Application
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.text.TextUtils
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.ClanBattlePeriod
import com.github.malitsplus.shizurunotes.data.ClanBattlePhase
import com.github.malitsplus.shizurunotes.data.Dungeon
import com.github.malitsplus.shizurunotes.data.EnemyRewardData
import com.github.malitsplus.shizurunotes.data.EquipmentPiece
import com.github.malitsplus.shizurunotes.data.GachaExchangeLineup
import com.github.malitsplus.shizurunotes.data.Quest
import com.github.malitsplus.shizurunotes.data.QuestArea
import com.github.malitsplus.shizurunotes.data.SecretDungeon
import com.github.malitsplus.shizurunotes.data.SecretDungeonPeriod
import com.github.malitsplus.shizurunotes.data.SekaiEvent
import com.github.malitsplus.shizurunotes.data.TowerArea
import com.github.malitsplus.shizurunotes.data.UnitCoefficient
import com.github.malitsplus.shizurunotes.data.WaveGroup
import com.github.malitsplus.shizurunotes.user.UserSettings
import com.github.malitsplus.shizurunotes.utils.FileUtils
import com.github.malitsplus.shizurunotes.utils.LogUtils
import com.github.malitsplus.shizurunotes.utils.Utils
import java.lang.reflect.Constructor
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.Random
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.isAccessible
import kotlin.reflect.jvm.javaConstructor

class DBHelper private constructor(
    val application: Application
) : SQLiteOpenHelper(application, Statics.DB_FILE_NAME, null, DB_VERSION) {

    companion object {
        const val DB_VERSION = 1

        @Volatile
        private lateinit var instance: DBHelper

        fun with(application: Application): DBHelper {
            synchronized(DBHelper::class.java) {
                instance = DBHelper(application)
            }
            return instance
        }

        @JvmStatic
        fun get(): DBHelper = instance
    }

    override fun onCreate(db: SQLiteDatabase) {}

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        dropAll(db)
        onCreate(db)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> cursor2List(
        cursor: Cursor,
        theClass: Class<*>
    ): List<T>? {
        val result: MutableList<T> = mutableListOf()
        val arrField = theClass.declaredFields
        try {
            while (cursor.moveToNext()) {
                if (cursor.isBeforeFirst) {
                    continue
                }
                val constructor = theClass.getDeclaredConstructor()
                val bean = constructor.newInstance() as T
                for (f in arrField) {
                    val columnName = f.name
                    val columnIdx = cursor.getColumnIndex(columnName)
                    if (columnIdx != -1) {
                        if (!f.isAccessible) {
                            f.isAccessible = true
                        }
                        val type = f.type
                        if (type == Byte::class.javaPrimitiveType) {
                            f[bean] = cursor.getShort(columnIdx).toByte()
                        } else if (type == Short::class.javaPrimitiveType) {
                            f[bean] = cursor.getShort(columnIdx)
                        } else if (type == Int::class.javaPrimitiveType) {
                            f[bean] = cursor.getInt(columnIdx)
                        } else if (type == Long::class.javaPrimitiveType) {
                            f[bean] = cursor.getLong(columnIdx)
                        } else if (type == String::class.java) {
                            f[bean] = cursor.getString(columnIdx)
                        } else if (type == ByteArray::class.java) {
                            f[bean] = cursor.getBlob(columnIdx)
                        } else if (type == Boolean::class.javaPrimitiveType) {
                            f[bean] = cursor.getInt(columnIdx) == 1
                        } else if (type == Float::class.javaPrimitiveType) {
                            f[bean] = cursor.getFloat(columnIdx)
                        } else if (type == Double::class.javaPrimitiveType) {
                            f[bean] = cursor.getDouble(columnIdx)
                        }
                    }
                }
                result.add(bean as T)
            }
        } catch (e: InstantiationException) {
            e.printStackTrace()
            return null
        } catch (e: IllegalAccessException) {
            e.printStackTrace()
            return null
        } finally {
            cursor.close()
        }
        return result
    }

    /***
     * 准备游标
     * @param tableName 表名
     * @param key WHERE [key] IN ([keyValue])
     * @param keyValue WHERE [key] IN ([keyValue])
     * @return 存有数据的游标
     */
    @SuppressLint("Recycle")
    private fun prepareCursor(
        tableName: String,
        key: String?,
        keyValue: List<String>?
    ): Cursor? {
        if (!FileUtils.checkFile(
                FileUtils.getDbFilePath()
            )
        ) return null
        val db = readableDatabase ?: return null
        return if (key == null || keyValue == null || keyValue.isEmpty()) {
            db.rawQuery("SELECT * FROM $tableName ", null)
        } else {
            val paraBuilder = StringBuilder()
            paraBuilder.append("(")
            for (s in keyValue) {
                if (!TextUtils.isEmpty(s)) {
                    paraBuilder.append("?")
                    paraBuilder.append(", ")
                }
            }
            paraBuilder.delete(paraBuilder.length - 2, paraBuilder.length)
            paraBuilder.append(")")
            db.rawQuery(
                "SELECT * FROM $tableName WHERE $key IN $paraBuilder ",
                keyValue.toTypedArray()
            )
        }
    }
    /******************* Method For Use  */
    /***
     * 由表名和类名无条件从数据库获取实体列表
     * @param tableName 表名
     * @param theClass 类名
     * @param <T> theClass的类
     * @return 生成的实体列表
    </T> */
    private fun <T> getBeanList(
        tableName: String,
        theClass: Class<*>
    ): List<T>? {
        val cursor = prepareCursor(tableName, null, null) ?: return null
        return cursor2List(cursor, theClass)
    }

    /***
     * 由表名、类名、条件键值从数据库获取实体列表
     * @param tableName 表名
     * @param theClass 类名
     * @param key WHERE [key] IN ([keyValue])
     * @param keyValues WHERE [key] IN ([keyValue])
     * @param <T> theClass的类
     * @return 生成的实体列表
    </T> */
    private fun <T> getBeanList(
        tableName: String,
        theClass: Class<*>,
        key: String?,
        keyValues: List<String>?
    ): List<T>? {
        val cursor = prepareCursor(tableName, key, keyValues) ?: return null
        return cursor2List(cursor, theClass)
    }

    /***
     * 由表名、类名、条件键值从数据库获取单个实体
     * @param tableName 表名
     * @param theClass 类名
     * @param key WHERE [key] IN ([keyValue])
     * @param keyValue WHERE [key] IN ([keyValue])
     * @param <T> theClass的类
     * @return 生成的实体
    </T> */
    private fun <T> getBean(
        tableName: String,
        theClass: Class<*>,
        key: String?,
        keyValue: String
    ): T? {
        val cursor =
            prepareCursor(tableName, key, listOf(keyValue)) ?: return null
        val data: List<T>? = cursor2List(cursor, theClass)
        return if (data?.isNotEmpty() == true) data[0] else null
    }

//    /***
//     * 由SQL语句、SQL中的键值从数据库获取单个实体
//     * @param sql SQL语句
//     * @param keyValue IN (?) => ?=keyValue
//     * @param theClass 类名
//     * @param <T> theClass的类
//     * @return 生成的实体
//    </T> */
//    @SuppressLint("Recycle")
//    private fun <T> getBeanByRaw(
//        sql: String?,
//        keyValue: String,
//        theClass: Class<*>
//    ): T? {
//        if (!Utils.checkFile(Statics.DB_PATH + Statics.DB_FILE)) return null
//        val cursor =
//            readableDatabase.rawQuery(sql, arrayOf(keyValue)) ?: return null
//        val data: List<T>? = cursor2List(cursor, theClass)
//        return if (data?.isNotEmpty() == true) data[0] else null
//    }

    // Reflection is slow, so resolve the constructor only once per class
    private class ColumnParam(val param: KParameter) {
        val name = param.annotations.filterIsInstance<Column>().firstOrNull()?.name ?: param.name
        val isOptional = param.isOptional
        val isNullable = param.type.isMarkedNullable
        val read: ((Cursor, Int) -> Any?)? = when (param.type.classifier) {
            Byte::class -> { cursor, i -> cursor.getShort(i).toByte() }
            Short::class -> { cursor, i -> cursor.getShort(i) }
            Int::class -> { cursor, i -> cursor.getInt(i) }
            Long::class -> { cursor, i -> cursor.getLong(i) }
            String::class -> { cursor, i -> cursor.getString(i) }
            ByteArray::class -> { cursor, i -> cursor.getBlob(i) }
            Boolean::class -> { cursor, i -> cursor.getInt(i) == 1 }
            Float::class -> { cursor, i -> cursor.getFloat(i) }
            Double::class -> { cursor, i -> cursor.getDouble(i) }
            else -> null
        }
    }

    private data class Mapping(val constructor: KFunction<Any>, val javaConstructor: Constructor<out Any>, val columns: List<ColumnParam>)

    private val USE_DEFAULT = Any()
    private val mappings = ConcurrentHashMap<KClass<*>, Mapping>()

    fun <T : Any> cursorToKotlinList(
        cursor: Cursor,
        kClass: KClass<T>
    ): List<T>? = buildList {
        val (constructor, javaConstructor, columns) = mappings.getOrPut(kClass) {
            val constructor = kClass.primaryConstructor?.apply { isAccessible = true }
                ?: (return null.also { LogUtils.e("constructor is null") })
            Mapping(constructor, constructor.javaConstructor!!, constructor.parameters.map { ColumnParam(it) })
        }

        try {
            val indexes = columns.map { cursor.getColumnIndex(it.name) }
            while (cursor.moveToNext()) {
                if (cursor.isBeforeFirst) continue

                val args = arrayOfNulls<Any>(columns.size)
                var useDefaults = false
                var validRow = true

                for ((i, column) in columns.withIndex()) {
                    if (column.read != null && indexes[i] != -1 && !cursor.isNull(indexes[i])) {
                        args[i] = column.read.invoke(cursor, indexes[i])
                    } else if (column.isOptional) {
                        args[i] = USE_DEFAULT
                        useDefaults = true
                    } else if (!column.isNullable) {
                        validRow = false
                        break
                    }
                }

                if (validRow) {
                    @Suppress("UNCHECKED_CAST")
                    add((if (useDefaults) constructor.callBy(columns.map { it.param }.zip(args).filter { it.second !== USE_DEFAULT }.toMap())
                    else javaConstructor.newInstance(*args)) as T)
                }
            }
        } catch (e: Exception) {
            LogUtils.e("Error converting cursor to ${kClass.simpleName}: ${e.message}")
            return null
        } finally {
            cursor.close()
        }
    }

    fun <T: Any> getKotlinListByRaw(
        sql: String?,
        kClass: KClass<T>
    ): List<T>? {
        if (!FileUtils.checkFile(FileUtils.getDbFilePath()))
            return null
        try {
            val cursor =
                sql?.let { readableDatabase.rawQuery(it, null) } ?: return null
            return cursorToKotlinList(cursor, kClass)
        } catch (e: Exception) {
            LogUtils.file(
                LogUtils.E, "getKotlinListByRaw", e.message, e.stackTrace
            )
            return null
        }
    }

    /***
     * Reads all columns without an entity class. Returns an empty list when the table doesn't exist
     */
    fun getContentRecords(sql: String): List<ContentRecord> {
        if (!FileUtils.checkFile(FileUtils.getDbFilePath())) return emptyList()
        return try {
            readableDatabase.rawQuery(sql, null).use { cursor ->
                val columns = cursor.columnNames
                List(cursor.count) {
                    cursor.moveToNext()
                    ContentRecord(columns.indices.associate { columns[it] to cursor.getString(it) })
                }
            }
        } catch (e: Exception) {
            LogUtils.file(LogUtils.E, "getContentRecords", e.message, e.stackTrace)
            emptyList()
        }
    }

    /***
     * 由SQL语句、SQL中的键值从数据库获取单个实体
     * @param sql SQL语句
     * @param keyValue IN (?) => ?=keyValue
     * @param theClass 类名
     * @param <T> theClass的类
     * @return 生成的实体
    </T> */
    @SuppressLint("Recycle")
    private fun <T> getBeanByRaw(
        sql: String?,
        theClass: Class<*>
    ): T? {
        if (!FileUtils.checkFile(
                FileUtils.getDbFilePath()
            )
        ) return null
        try {
            val cursor =
                sql?.let { readableDatabase.rawQuery(it, null) } ?: return null
            val data: List<T>? = cursor2List(cursor, theClass)
            return if (data?.isNotEmpty() == true) data[0] else null
        } catch (e: Exception) {
            LogUtils.file(
                LogUtils.E, "getBeanByRaw", e.message, e.stackTrace
            )
            return null
        }
    }

//    /***
//     * 由SQL语句无条件从数据库获取实体列表
//     * @param sql SQL语句
//     * @param theClass 类名
//     * @param <T> theClass的类
//     * @return 生成的实体列表
//    </T> */
//    @SuppressLint("Recycle")
//    private fun <T> getBeanListByRaw(
//        sql: String?,
//        theClass: Class<*>
//    ): List<T>? {
//        if (!Utils.checkFile(Statics.DB_PATH + Statics.DB_FILE)) return null
//        val cursor = readableDatabase.rawQuery(sql, null) ?: return null
//        return cursor2List(cursor, theClass)
//    }

    /***
     * 由SQL语句无条件从数据库获取实体列表
     * @param sql SQL语句
     * @param keyValue 替换？的值
     * @param theClass 类名
     * @param <T> theClass的类
     * @return 生成的实体列表
    </T> */
    @SuppressLint("Recycle")
    private fun <T> getBeanListByRaw(
        sql: String?,
        theClass: Class<*>
    ): List<T>? {
        if (!FileUtils.checkFile(
                FileUtils.getDbFilePath()
            )
        ) return null
        try {
            val cursor =
                sql?.let { readableDatabase.rawQuery(it, null) } ?: return null
            return cursor2List(cursor, theClass)
        } catch (e: Exception) {
            LogUtils.file(
                LogUtils.E, "getBeanListByRaw", e.message, e.stackTrace
            )
            return null
        }
    }

    /***
     * 删除所有表
     * @param db
     */
    private fun dropAll(db: SQLiteDatabase) {
        val sqls: MutableList<String> =
            ArrayList()
        val op = "DROP TABLE IF EXISTS "
        for (field in this.javaClass.declaredFields) {
            if (field.name.startsWith("TABLE_NAME")) {
                try {
                    sqls.add(op + field[this])
                } catch (e: IllegalAccessException) {
                    e.printStackTrace()
                }
            }
        }
        for (sql in sqls) {
            db.execSQL(sql)
        }
    }

    /***
     * 删除表
     * @param tableName
     * @return
     */
    fun dropTable(tableName: String): Boolean {
        return try {
            writableDatabase.execSQL("DROP TABLE IF EXISTS $tableName")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /***
     * 获取查询语句的第一行第一列值
     * @param sql
     * @return
     */
    private fun getOne(sql: String?): String? {
        if (!FileUtils.checkFile(
                FileUtils.getDbFilePath()
            )
        ) return null
        val cursor = sql?.let { readableDatabase.rawQuery(it, null) } ?: return null
        cursor.moveToNext()
        val result = cursor.getString(0)
        cursor.close()
        return result
    }

    /***
     * Whether the table exists. Old databases may lack the tables of new content
     */
    private fun tableExists(tableName: String): Boolean {
        return getOne("SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='$tableName'") == "1"
    }

    /***
     * count
     * @param sql
     * @return
     */
    private fun getCount(sql: String?): Int? {
        if (!FileUtils.checkFile(
                FileUtils.getDbFilePath()
            )
        ) return null
        val cursor = sql?.let { readableDatabase.rawQuery(it, null) } ?: return null
        cursor.moveToFirst()
        val result = cursor.getInt(0)
        cursor.close()
        return result
    }

    /***
     * 获取 int-string map
     * @param sql
     * @return
     */
    private fun getIntStringMap(
        sql: String,
        key: String?,
        value: String?
    ): MutableMap<Int, String>? {
        if (!FileUtils.checkFile(
                FileUtils.getDbFilePath()
            )
        ) return null
        val cursor = readableDatabase.rawQuery(sql, null)
        val result: MutableMap<Int, String> = HashMap()
        while (cursor.moveToNext()) {
            val keyIndex = cursor.getColumnIndex(key)
            val valueIndex = cursor.getColumnIndex(value)
            if (keyIndex >= 0 && valueIndex >= 0)
                result[cursor.getInt(keyIndex)] = cursor.getString(valueIndex)
        }
        cursor.close()
        return result
    }

    private fun getIntLocalDateTimeMap(
        sql: String,
        key: String?,
        value: String?
    ): MutableMap<Int, LocalDateTime>? {
        if (!FileUtils.checkFile(
                FileUtils.getDbFilePath()
            )
        ) return null
        val cursor = readableDatabase.rawQuery(sql, null)
        val result: MutableMap<Int, LocalDateTime> = HashMap()
        while (cursor.moveToNext()) {
            val keyIndex = cursor.getColumnIndex(key)
            val valueIndex = cursor.getColumnIndex(value)
            if (keyIndex >= 0 && valueIndex >= 0)
                result[cursor.getInt(keyIndex)] = LocalDateTime.parse(cursor.getString(valueIndex))
        }
        cursor.close()
        return result
    }

    /************************* public field **************************/

    /***
     * 获取角色基础数据
     */
    fun getCharaBase(): List<UnitBasic>? {
        val isConvertible =
            getOne("SELECT count(*) FROM sqlite_master WHERE type='table' AND name='unit_conversion'")!! != "0"

        val uc_id = if (isConvertible)
            """,uc.unit_id 'unit_conversion_id'"""
        else
            """"""
        val uc_table = if (isConvertible)
            """LEFT JOIN unit_conversion as uc ON ud.unit_id = uc.original_unit_id"""
        else
            """"""

        // Old databases may not have these tables
        val hasTalent = tableExists("unit_talent")
        val talentColumn = if (hasTalent) ",ut.talent_id" else ""
        val talentTable = if (hasTalent) "LEFT JOIN unit_talent AS ut ON ud.unit_id = ut.unit_id" else ""
        val hasRole = tableExists("unit_role_data") && tableExists("unit_role_type")
        val roleColumn = if (hasRole) ",IFNULL(ur.unit_role_id, 0) 'role_id', IFNULL(urt.unit_role_name, '') 'role_name'" else ""
        val roleTable = if (hasRole)
            """LEFT JOIN unit_role_data AS ur ON ud.unit_id = ur.unit_id
            LEFT JOIN unit_role_type AS urt ON ur.unit_role_id = urt.unit_role_id"""
        else
            ""

        val sqlString = """
            SELECT ud.unit_id
            ,ud.unit_name
            ,ud.kana
            ,ud.prefab_id
            ,ud.move_speed
            ,ud.search_area_width
            ,ud.atk_type
            ,ud.normal_atk_cast_time
            ,ud.guild_id
            ,ud.comment
            ,ud.start_time
            ,up.age
            ,up.guild
            ,up.race
            ,up.height
            ,up.weight
            ,up.birth_month
            ,up.birth_day
            ,up.blood_type
            ,up.favorite
            ,up.voice
            ,up.catch_copy
            ,up.self_text
            $talentColumn
            $roleColumn
            $uc_id
            ,IFNULL(au.unit_name, ud.unit_name) 'actual_name' 
            FROM unit_data AS ud 
            JOIN unit_profile AS up ON ud.unit_id = up.unit_id 
            LEFT JOIN actual_unit_background AS au ON substr(ud.unit_id,1,4) = substr(au.unit_id,1,4)
            $talentTable
            $roleTable
            $uc_table
            WHERE ud.comment <> ''
            AND ud.unit_id < 400000 
        """
        return getKotlinListByRaw(sqlString, UnitBasic::class)
    }

    /***
     * 获取角色星级数据
     */
    fun getUnitRarity(unitId: Int): UnitRarity? {
        val sqlString = """
            SELECT * 
            FROM unit_rarity 
            WHERE unit_id=$unitId 
            ORDER BY rarity DESC 
        """
        return getKotlinListByRaw(sqlString, UnitRarity::class)?.firstOrNull()
    }

    // Without unitId, read all characters at once instead of querying them one by one
    private fun whereUnit(unitId: Int?): String = unitId?.let { "WHERE unit_id=$it" } ?: ""

    /***
     * 获取角色星级数据
     */
    fun getUnitRarityList(unitId: Int? = null): List<UnitRarity>? {
        val sqlString = """
            SELECT * 
            FROM unit_rarity 
            ${whereUnit(unitId)} 
            ORDER BY rarity DESC 
        """
        return getKotlinListByRaw(sqlString, UnitRarity::class)
    }

    /***
     * 获取角色剧情数据
     */
    fun getCharaStoryStatus(charaId: Int): List<CharaStoryStatusData>? {
        // chara_id_1–10, more in newer databases
        val columns = readableDatabase.rawQuery("SELECT * FROM chara_story_status LIMIT 0", null)
            .use { cursor -> cursor.columnNames.filter { it.startsWith("chara_id_") } }
        val sqlString = """
            SELECT a.*, d.love_level
            FROM chara_story_status AS a 
            INNER JOIN story_detail AS d ON d.story_id = a.story_id
            WHERE $charaId IN (${columns.joinToString()})
        """
        return getKotlinListByRaw(sqlString, CharaStoryStatusData::class)
    }

    /***
     * 获取角色Rank汇总数据
     * @param unitId 角色id
     * @return
     */
    fun getCharaPromotionStatus(unitId: Int? = null): List<PromotionStatus>? {
        val sqlString = """
            SELECT * 
            FROM unit_promotion_status 
            ${whereUnit(unitId)} 
            ORDER BY promotion_level DESC 
        """
        return getKotlinListByRaw(sqlString, PromotionStatus::class)
    }

    fun getCharaPromotionBonus(unitId: Int? = null): List<PromotionStatus>? {
        val sqlString = """
            SELECT * 
            FROM promotion_bonus 
            ${whereUnit(unitId)} 
            ORDER BY promotion_level DESC 
        """
        return getKotlinListByRaw(sqlString, PromotionStatus::class)
    }

    /***
     * 获取角色装备数据
     * @param unitId 角色id
     * @return
     */
    fun getCharaPromotion(unitId: Int? = null): List<UnitPromotion>? {
        val sqlString = """
            SELECT * 
            FROM unit_promotion 
            ${whereUnit(unitId)}
            ORDER BY promotion_level DESC 
        """
        return getKotlinListByRaw(sqlString, UnitPromotion::class)
    }

    /***
     * 获取装备数据
     * @param slots 装备ids
     * @return
     */
    fun getEquipments(slots: ArrayList<Int>?): List<EquipmentData>? {
        val sqlString = """
            SELECT 
            a.*
            ,b.max_equipment_enhance_level 
            FROM equipment_data a, 
            ( SELECT promotion_level, max( equipment_enhance_level ) max_equipment_enhance_level FROM equipment_enhance_data GROUP BY promotion_level ) b 
            WHERE a.promotion_level = b.promotion_level 
            AND a.equipment_id IN ( ${Utils.splitIntegerWithComma(slots)} ) 
        """
        return getKotlinListByRaw(sqlString, EquipmentData::class)
    }

    /***
     * 获取所有装备数据
     */
    fun getEquipmentAll(): List<EquipmentData>? {
        val sqlString = """
            SELECT 
            a.* 
            ,ifnull(b.max_equipment_enhance_level, 0) 'max_equipment_enhance_level'
            ,e.description 'catalog' 
            ,substr(a.equipment_id,3,1) * 10 + substr(a.equipment_id,6,1) 'rarity' 
            ,f.condition_equipment_id_1
            ,f.consume_num_1
            ,f.condition_equipment_id_2
            ,f.consume_num_2
            ,f.condition_equipment_id_3
            ,f.consume_num_3
            ,f.condition_equipment_id_4
            ,f.consume_num_4
            ,f.condition_equipment_id_5
            ,f.consume_num_5
            ,f.condition_equipment_id_6
            ,f.consume_num_6
            ,f.condition_equipment_id_7
            ,f.consume_num_7
            ,f.condition_equipment_id_8
            ,f.consume_num_8
            ,f.condition_equipment_id_9
            ,f.consume_num_9
            ,f.condition_equipment_id_10
            ,f.consume_num_10
            FROM equipment_data a  
            LEFT JOIN ( SELECT promotion_level, max( equipment_enhance_level ) max_equipment_enhance_level FROM equipment_enhance_data GROUP BY promotion_level ) b ON a.promotion_level = b.promotion_level 
            LEFT JOIN equipment_enhance_rate AS e ON a.equipment_id=e.equipment_id
            LEFT JOIN equipment_craft AS f ON a.equipment_id = f.equipment_id
            WHERE a.equipment_id < 113000 or (a.equipment_id > 1000000 and a.equipment_id < 11000000)
            ORDER BY a.require_level DESC, a.equipment_id ASC 
        """
        return getKotlinListByRaw(sqlString, EquipmentData::class)
    }

    /***
     * 获取装备强化数据
     * @param slots 装备ids
     * @return
     */
    fun getEquipmentEnhance(slots: ArrayList<Int>?): List<EquipmentEnhanceData>? {
        val sqlString = """
            SELECT * 
            FROM equipment_enhance_rate 
            WHERE equipment_id IN ( ${Utils.splitIntegerWithComma(slots)} ) 
        """
        return getKotlinListByRaw(sqlString, EquipmentEnhanceData::class)
    }

    /***
     * 获取装备强化数据
     * @param id 装备ids
     * @return
     */
    fun getEquipmentEnhance(equipmentId: Int): EquipmentEnhanceData? {
        val sqlString = """
            SELECT * 
            FROM equipment_enhance_rate 
            WHERE equipment_id = $equipmentId 
        """
        return getKotlinListByRaw(sqlString, EquipmentEnhanceData::class)?.firstOrNull()
    }

    /***
     * 获取所有装备强化数据
     */
    fun getEquipmentEnhance(): List<EquipmentEnhanceData>? {
        val sqlString = """
            SELECT * 
            FROM equipment_enhance_rate 
        """
        return getKotlinListByRaw(sqlString, EquipmentEnhanceData::class)
    }

    /***
     * 获取专属装备数据
     * @param unitId 角色id
     * @return
     */
    fun getUniqueEquipment(unitId: Int): List<UniqueEquipmentData>? {
        var uniqueEquipmentTableName = "unit_unique_equipment"
        val uniqueEquipmentTableCount = getOne(
            """
            SELECT COUNT(*) 
            FROM sqlite_master 
            WHERE type='table' 
            AND name='$uniqueEquipmentTableName'"""
        )
        if (!uniqueEquipmentTableCount.equals("1")) {
            uniqueEquipmentTableName = "unit_unique_equip"
        }

        val sqlString = """
            SELECT e.*
            ,c.item_id_1
            ,c.consume_num_1
            ,c.item_id_2
            ,c.consume_num_2
            ,c.item_id_3
            ,c.consume_num_3
            ,c.item_id_4
            ,c.consume_num_4
            ,c.item_id_5
            ,c.consume_num_5
            ,c.item_id_6
            ,c.consume_num_6
            ,c.item_id_7
            ,c.consume_num_7
            ,c.item_id_8
            ,c.consume_num_8 
            ,c.item_id_9
            ,c.consume_num_9
            ,c.item_id_10
            ,c.consume_num_10
            ,u.equip_slot
            FROM unique_equipment_data AS e 
            JOIN $uniqueEquipmentTableName AS u ON e.equipment_id=u.equip_id 
            LEFT JOIN unique_equipment_craft AS c ON e.equipment_id=c.equip_id
            WHERE u.unit_id=$unitId 
            ORDER BY u.equip_slot
        """
        return getKotlinListByRaw(sqlString, UniqueEquipmentData::class)
    }

    /***
     * 获取专属装备强化数据
     * @param unitId 角色id
     * @return
     */
    fun getUniqueEquipmentEnhance(unitId: Int, equipSlot: Int): List<UniqueEquipmentEnhanceData>? {
        var enhanceTableName = "unique_equip_enhance_rate"
        val enhanceTableCount = getOne(
            """
            SELECT COUNT(*) 
            FROM sqlite_master 
            WHERE type='table' 
            AND name='$enhanceTableName'"""
        )
        if (!enhanceTableCount.equals("1")) {
            enhanceTableName = "unique_equipment_enhance_rate"
        }

        var uniqueEquipmentTableName = "unit_unique_equipment"
        val uniqueEquipmentTableCount = getOne(
            """
            SELECT COUNT(*) 
            FROM sqlite_master 
            WHERE type='table' 
            AND name='$uniqueEquipmentTableName'"""
        )
        if (!uniqueEquipmentTableCount.equals("1")) {
            uniqueEquipmentTableName = "unit_unique_equip"
        }

        val sqlString = """
            SELECT e.* 
            FROM $enhanceTableName AS e 
            JOIN $uniqueEquipmentTableName AS u ON e.equipment_id=u.equip_id 
            WHERE u.unit_id=$unitId and u.equip_slot=$equipSlot
        """
        return getKotlinListByRaw(sqlString, UniqueEquipmentEnhanceData::class)
    }

    fun getUniqueEquipmentRankUp(equipmentId: Int): List<UniqueEquipmentRankUp> {
        return getKotlinListByRaw(
            "SELECT * FROM unique_equipment_rankup WHERE equip_id = $equipmentId",
            UniqueEquipmentRankUp::class
        ).orEmpty()
    }

    /***
     * Unlock rarity 6
     * @param unitID
     * @return
     */
    fun getUnlockRarity6(unitId: Int): List<UnlockRarity6Data>? {
        val sqlString = """
            SELECT * 
            FROM unlock_rarity_6 as u
            WHERE u.unit_id=$unitId
            AND u.unlock_level > 0
        """
        return getKotlinListByRaw(sqlString, UnlockRarity6Data::class)
    }

    /***
     * Get all EX equipment
     */
    fun getExEquipmentAll(): List<ExEquipmentData> {
        if (!tableExists("ex_equipment_data")) return emptyList()
        val sqlString = if (tableExists("ex_equipment_category"))
            """
            SELECT e.*, IFNULL(c.category_name, '') 'category_name', IFNULL(c.outline, '') 'outline'
            FROM ex_equipment_data AS e
            LEFT JOIN ex_equipment_category AS c ON e.category = c.category
            ORDER BY e.ex_equipment_id
            """
        else
            "SELECT * FROM ex_equipment_data ORDER BY ex_equipment_id"
        return getKotlinListByRaw(sqlString, ExEquipmentData::class).orEmpty()
    }

    /***
     * Get the EX equipment categories a character can equip
     */
    fun getUnitExEquipmentSlots(): List<UnitExEquipmentSlot> {
        if (!tableExists("unit_ex_equipment_slot")) return emptyList()
        return getKotlinListByRaw("SELECT * FROM unit_ex_equipment_slot", UnitExEquipmentSlot::class).orEmpty()
    }

    /***
     * Maximum enhance level of ★1–4. The table has one invalid row for ★5
     */
    fun getExEquipmentMaxLevels(): List<ExEquipmentMaxLevel> {
        if (!tableExists("ex_equipment_enhance_data")) return emptyList()
        return getKotlinListByRaw(
            "SELECT rarity, COUNT(*) 'max_level' FROM ex_equipment_enhance_data WHERE rarity <= 4 GROUP BY rarity",
            ExEquipmentMaxLevel::class
        ).orEmpty()
    }

    fun getExEquipmentEnhances(rarity: Int): List<ExEquipmentEnhanceData> {
        if (!tableExists("ex_equipment_enhance_data")) return emptyList()
        return getKotlinListByRaw(
            "SELECT * FROM ex_equipment_enhance_data WHERE rarity = $rarity ORDER BY enhance_level",
            ExEquipmentEnhanceData::class
        ).orEmpty()
    }

    fun getExEquipmentRankUps(rarity: Int): List<ExEquipmentRankUpData> {
        if (!tableExists("ex_equipment_rankup_data")) return emptyList()
        return getKotlinListByRaw(
            "SELECT * FROM ex_equipment_rankup_data WHERE rarity = $rarity",
            ExEquipmentRankUpData::class
        ).orEmpty()
    }

    /***
     * Sub stats of ★5
     */
    fun getExEquipmentSubStatuses(): List<ExEquipmentSubStatusData> {
        if (!tableExists("ex_equipment_sub_status") || !tableExists("ex_equipment_sub_status_group")) return emptyList()
        return getKotlinListByRaw(
            """
            SELECT g.ex_equipment_id, s.*
            FROM ex_equipment_sub_status_group AS g
            JOIN ex_equipment_sub_status AS s ON g.group_id = s.group_id
            ORDER BY g.ex_equipment_id, s.status
            """,
            ExEquipmentSubStatusData::class
        ).orEmpty()
    }

    /***
     * Enhance values of role mastery. unit_role_mastery_id has one invalid row
     */
    fun getRoleMasteries(): List<RoleMasteryData> {
        if (!tableExists("unit_role_mastery_id") || !tableExists("unit_role_mastery_enhance_data")) return emptyList()
        return getKotlinListByRaw(
            """
            SELECT m.unit_role_id, e.*
            FROM unit_role_mastery_id AS m
            JOIN unit_role_mastery_enhance_data AS e ON m.mastery_id = e.mastery_id
            WHERE m.unit_role_id > 0 AND m.slot_id BETWEEN 1 AND 4
            """,
            RoleMasteryData::class
        ).orEmpty()
    }

    /***
     * Get the talent names
     */
    fun getTalents(): List<TalentData> {
        if (!tableExists("talent")) return emptyList()
        return getKotlinListByRaw("SELECT * FROM talent ORDER BY talent_id", TalentData::class).orEmpty()
    }

    /***
     * Get item data
     * @param itemId
     * @return
     */
    fun getItemData(itemId: Int): ItemData? {
        val sqlString = """
            SELECT *
            FROM item_data as i
            WHERE i.item_id=$itemId
        """
        return getKotlinListByRaw(sqlString, ItemData::class)?.firstOrNull()
    }

    /***
     * 获取角色技能数据
     * @param unitId
     * @return
     */
    fun getUnitSkillData(): List<UnitSkillData>? {
        val sqlString = """
            SELECT * 
            FROM unit_skill_data 
        """
        return getKotlinListByRaw(sqlString, UnitSkillData::class)
    }

    /***
     * 获取技能数据
     * @param skillId
     * @return
     */
    fun getSkillData(skillId: Int): SkillData? {
        val sqlString = """
            SELECT * 
            FROM skill_data 
            WHERE skill_id=$skillId 
        """
        return getKotlinListByRaw(sqlString, SkillData::class)?.firstOrNull()
    }

    fun getSkillData(skillIds: Collection<Int>): List<SkillData>? {
        return getKotlinListByRaw("SELECT * FROM skill_data WHERE skill_id IN (${skillIds.joinToString()})", SkillData::class)
    }

    /***
     * 获取技能动作数据
     * @param actionId
     * @return
     */
    fun getSkillAction(actionId: Int): SkillAction? {
        val sqlString = """
            SELECT * 
            FROM skill_action 
            WHERE action_id=$actionId 
        """
        return getKotlinListByRaw(sqlString, SkillAction::class)?.firstOrNull()
    }

    fun getSkillActions(actionIds: Collection<Int>): List<SkillAction>? {
        return getKotlinListByRaw("SELECT * FROM skill_action WHERE action_id IN (${actionIds.joinToString()})", SkillAction::class)
    }

    fun getSkillActionClasses(): List<SkillAction>? {
        val sqlString = """
            select DISTINCT action_type 
            from skill_action 
            where action_id < 200000000
            order by action_type ASC                
        """
        return getKotlinListByRaw(sqlString, SkillAction::class)
    }

    /***
     * 获取行动顺序
     * @param unitId
     * @return
     */
    fun getUnitAttackPattern(unitId: Int? = null): List<UnitAttackPattern>? {
        val sqlString = """
            SELECT * 
            FROM unit_attack_pattern 
            ${whereUnit(unitId)} 
            ORDER BY pattern_id 
        """
        return getKotlinListByRaw(sqlString, UnitAttackPattern::class)
    }

    /***
     * 获取会战期次
     * @param
     * @return
     */
    fun getClanBattlePeriod(): List<ClanBattlePeriod>? {
        val sqlString = """
            SELECT cbp.* 
            FROM clan_battle_period as cbp
            INNER JOIN clan_battle_schedule as cbs
            ON cbp.clan_battle_id = cbs.clan_battle_id
            INNER JOIN clan_battle_2_map_data as map
            ON cbp.clan_battle_id = map.clan_battle_id
            WHERE cbp.clan_battle_id > 1014 
            GROUP BY cbp.clan_battle_id
            ORDER BY cbp.clan_battle_id DESC
        """
        return getKotlinListByRaw(sqlString, ClanBattlePeriod::class)
    }

    /***
     * 获取会战Boss图标
     * @param clanBattleId
     * @return
     */
    fun getClanBattleBossIcons(clanBattleId: Int): List<String> {
        if (!FileUtils.checkFile(FileUtils.getDbFilePath())) return emptyList()

        val mapSql = "SELECT wave_group_id_1, wave_group_id_2, wave_group_id_3, wave_group_id_4, wave_group_id_5 FROM clan_battle_2_map_data WHERE clan_battle_id = $clanBattleId LIMIT 1"
        val cursorMap = readableDatabase.rawQuery(mapSql, null)
        val waveGroupIds = mutableListOf<Int>()
        if (cursorMap.moveToFirst()) {
            for (i in 0 until 5) {
                val waveId = cursorMap.getInt(i)
                if (waveId != 0) {
                    waveGroupIds.add(waveId)
                }
            }
        }
        cursorMap.close()
        if (waveGroupIds.isEmpty()) return emptyList()

        val enemyParameter = if (UserSettings.get().getUserServer() == "jp")
            "(SELECT * FROM enemy_parameter UNION ALL SELECT * FROM sre_enemy_parameter)"
        else
            "enemy_parameter"

        val iconUrls = mutableListOf<String>()
        for (waveId in waveGroupIds) {
            val sqlString = """
                SELECT u.prefab_id
                FROM wave_group_data w
                JOIN $enemyParameter e ON w.enemy_id_1 = e.enemy_id
                JOIN unit_enemy_data u ON e.unit_id = u.unit_id
                WHERE w.wave_group_id = $waveId
                LIMIT 1
            """
            val cursor = readableDatabase.rawQuery(sqlString, null)
            if (cursor.moveToFirst()) {
                val prefabId = cursor.getInt(0)
                val iconUrl = if (prefabId in 100000..199999) {
                    Statics.SHADOW_ICON_URL.format(prefabId + 30)
                } else {
                    Statics.ICON_URL.format(prefabId)
                }
                iconUrls.add(iconUrl)
            }
            cursor.close()
        }
        return iconUrls
    }

    /***
     * 获取会战期次
     * @param
     * @return
     */
    fun getClanBattleTrainingPeriod(): List<ClanBattlePeriod>? {
        val sqlString = """
            SELECT 
            training_id,
            clan_battle_id,
            battle_start_time as start_time,
            battle_end_time as end_time
            FROM clan_battle_training_schedule 
            WHERE clan_battle_id > 1030 
            ORDER BY clan_battle_id DESC
        """
        return getKotlinListByRaw(sqlString, ClanBattlePeriod::class)
    }

    /***
     * 获取会战phase
     * @param
     * @return
     */
    fun getClanBattlePhase(clanBattleId: Int): List<ClanBattlePhase>? {
        val sqlString = """
            SELECT DISTINCT 
            phase 
            ,wave_group_id_1 
            ,wave_group_id_2 
            ,wave_group_id_3 
            ,wave_group_id_4 
            ,wave_group_id_5 
            FROM clan_battle_2_map_data WHERE clan_battle_id=$clanBattleId 
            ORDER BY phase DESC 
        """
        return getKotlinListByRaw(sqlString, ClanBattlePhase::class)
    }

    /***
     * 获取wave
     * @param
     * @return
     */
    fun getWaveGroupData(waveGroupList: List<Int>): List<WaveGroup>? {
        val sqlString = """
            SELECT * 
            FROM wave_group_data 
            WHERE wave_group_id IN ( ${waveGroupList.joinToString(", ")} ) 
        """
        return getKotlinListByRaw(sqlString, WaveGroup::class)
    }

    /***
     * 获取wave
     * @param
     * @return
     */
    fun getWaveGroupData(waveGroupId: Int): WaveGroup? {
        val sqlString = """
            SELECT * 
            FROM wave_group_data 
            WHERE wave_group_id = $waveGroupId 
        """
        return getKotlinListByRaw(sqlString, WaveGroup::class)?.firstOrNull()
    }

    /***
     * 获取enemyList
     * @param
     * @return
     */
    fun getEnemy(enemyIdList: List<Int>): List<EnemyData>? {
        val enemyParameter = if (UserSettings.get().getUserServer() == "jp")
            "(SELECT * FROM enemy_parameter UNION ALL SELECT * FROM sre_enemy_parameter)"
        else
            "enemy_parameter"
        return getEnemyFrom(enemyParameter, enemyIdList)
    }

    private fun getEnemyFrom(enemyParameter: String, enemyIdList: List<Int>): List<EnemyData>? {
        val sqlString = """
            SELECT 
            a.* 
            ,b.union_burst 
            ,b.union_burst_evolution 
            ,b.main_skill_1 
            ,b.main_skill_evolution_1 
            ,b.main_skill_2 
            ,b.main_skill_evolution_2 
            ,b.ex_skill_1 
            ,b.ex_skill_evolution_1 
            ,b.main_skill_3 
            ,b.main_skill_4 
            ,b.main_skill_5 
            ,b.main_skill_6 
            ,b.main_skill_7 
            ,b.main_skill_8 
            ,b.main_skill_9 
            ,b.main_skill_10 
            ,b.ex_skill_2 
            ,b.ex_skill_evolution_2 
            ,b.ex_skill_3 
            ,b.ex_skill_evolution_3 
            ,b.ex_skill_4 
            ,b.ex_skill_evolution_4 
            ,b.ex_skill_5 
            ,b.sp_skill_1 
            ,b.ex_skill_evolution_5 
            ,b.sp_skill_2 
            ,b.sp_skill_3 
            ,b.sp_skill_4 
            ,b.sp_skill_5 
            ,c.child_enemy_parameter_1 
            ,c.child_enemy_parameter_2 
            ,c.child_enemy_parameter_3 
            ,c.child_enemy_parameter_4 
            ,c.child_enemy_parameter_5 
            ,u.prefab_id 
            ,u.atk_type 
            ,u.normal_atk_cast_time
            ,u.search_area_width
            ,u.comment
            ,u.unit_name
            FROM 
            unit_skill_data b 
            ,$enemyParameter a 
            LEFT JOIN enemy_m_parts c ON a.enemy_id = c.enemy_id 
            LEFT JOIN unit_enemy_data u ON a.unit_id = u.unit_id 
            WHERE 
            a.unit_id = b.unit_id 
            AND a.enemy_id in ( ${enemyIdList.joinToString(", ")} )  
        """
        return getKotlinListByRaw(sqlString, EnemyData::class)
    }

    /***
     * 获取第一个enemy
     * @param
     * @return
     */
    fun getEnemy(enemyId: Int): EnemyData? {
        return getEnemy(listOf(enemyId))?.firstOrNull()
            ?: getTowerEnemy(listOf(enemyId))?.firstOrNull()
            ?: ContentTables.enemyTables.keys.firstNotNullOfOrNull { getEnemies(it, listOf(enemyId)).firstOrNull() }
    }

    /*** ********************** Shared by new content **************************/

    /***
     * Get a wave of the new content, including its enemies
     * @param prefix a table prefix in [ContentTables.enemyTables]
     */
    fun getWaveGroup(prefix: String, waveGroupId: Int): WaveGroup? {
        val tableName = "${prefix}_wave_group_data"
        if (prefix !in ContentTables.enemyTables || !tableExists(tableName)) return null
        val sqlString = """
            SELECT *
            FROM $tableName
            WHERE wave_group_id = $waveGroupId
        """
        return getKotlinListByRaw(sqlString, WaveGroup::class)?.firstOrNull()?.apply {
            enemyList = getEnemies(
                prefix, listOf(enemyId1, enemyId2, enemyId3, enemyId4, enemyId5).filter { it != 0 }
            ).map { it.enemy }
        }
    }

    /***
     * Get enemies of the new content in the order of enemyIds
     * @param prefix a table prefix in [ContentTables.enemyTables]
     */
    fun getEnemies(prefix: String, enemyIds: List<Int>): List<EnemyData> {
        val tableName = ContentTables.enemyTables[prefix]
        if (tableName == null || !tableExists(tableName)) return emptyList()
        val enemyMap = getEnemyFrom(tableName, enemyIds).orEmpty().associateBy { it.enemyId }
        return enemyIds.mapNotNull { enemyMap[it] }
    }

    /** Talents that deal more damage to an enemy */
    fun getWeakTalents(enemyId: Int): List<Int> = getContentRecords(
        "SELECT w.* FROM enemy_talent_weakness k JOIN talent_weakness w ON w.resist_id = k.resist_id WHERE k.enemy_id = $enemyId"
    ).firstOrNull()?.let { record -> (1..5).filter { record.int("talent_$it") > 100 } }.orEmpty()

    /***
     * Get rewards of the new content
     * @param table a table name in [ContentTables.rewardKeys]
     */
    fun getRewardGroup(table: String, id: Int): RewardGroup {
        val key = ContentTables.rewardKeys[table]
        if (key == null || !tableExists(table)) return RewardGroup()
        val sqlString = "SELECT * FROM $table WHERE $key = $id"
        // Same column names as enemy_reward_data, missing columns get their default values
        return RewardGroup(getKotlinListByRaw(sqlString, EnemyRewardData::class).orEmpty().flatMap { it.rewardList })
    }

    /***
     * Get battle effects of the new content
     * @param table a table name in [ContentTables.battleEffectConditions]
     */
    fun getBattleEffects(table: String, questId: Int): List<BattleEffect> {
        val condition = ContentTables.battleEffectConditions[table]
        if (condition == null || !tableExists(table)) return emptyList()
        val sqlString = "SELECT * FROM $table WHERE ${condition.format(Locale.US, questId)}"
        return getKotlinListByRaw(sqlString, BattleEffect::class).orEmpty()
    }

    /***
     * 获取敌人抗性值
     * @param
     * @return
     */
    fun getResistData(resistStatusId: Int): ResistData? {
        val sqlString = """
            SELECT * 
            FROM resist_data 
            WHERE resist_status_id=$resistStatusId  
        """
        return getKotlinListByRaw(sqlString, ResistData::class)?.firstOrNull()
    }

    /***
     * 获取友方召唤物
     */
    fun getUnitMinion(minionId: Int): UnitMinion? {
        val sqlString = """
            SELECT
            a.*,
            b.union_burst,
            b.union_burst_evolution,
            b.main_skill_1,
            b.main_skill_evolution_1,
            b.main_skill_2,
            b.main_skill_evolution_2,
            b.ex_skill_1,
            b.ex_skill_evolution_1,
            b.main_skill_3,
            b.main_skill_4,
            b.main_skill_5,
            b.main_skill_6,
            b.main_skill_7,
            b.main_skill_8,
            b.main_skill_9,
            b.main_skill_10,
            b.ex_skill_2,
            b.ex_skill_evolution_2,
            b.ex_skill_3,
            b.ex_skill_evolution_3,
            b.ex_skill_4,
            b.ex_skill_evolution_4,
            b.ex_skill_5,
            b.sp_skill_1,
            b.ex_skill_evolution_5,
            b.sp_skill_2,
            b.sp_skill_3,
            b.sp_skill_4,
            b.sp_skill_5
        FROM
            unit_skill_data b,
            unit_data a
        WHERE
            a.unit_id = b.unit_id
            AND a.unit_id = $minionId
        """
        return getKotlinListByRaw(sqlString, UnitMinion::class)?.firstOrNull()
    }

    /***
     * 获取敌方召唤物
     */
    fun getEnemyMinion(enemyId: Int): EnemyData? {
        val sqlString = """
            SELECT
            d.unit_name,
            d.prefab_id,
            d.search_area_width,
            d.atk_type,
            d.move_speed,
            a.*,
            b.*,
            d.normal_atk_cast_time,
            c.child_enemy_parameter_1,
            c.child_enemy_parameter_2,
            c.child_enemy_parameter_3,
            c.child_enemy_parameter_4,
            c.child_enemy_parameter_5
            FROM
            enemy_parameter a
            JOIN unit_skill_data AS b ON a.unit_id = b.unit_id
            JOIN unit_enemy_data AS d ON a.unit_id = d.unit_id
            LEFT JOIN enemy_m_parts c ON a.enemy_id = c.enemy_id
            WHERE a.enemy_id = $enemyId
        """
        return getKotlinListByRaw(sqlString, EnemyData::class)?.firstOrNull()
    }

    fun getStills() {

    }

    /***
     * 获取迷宫bossList
     * @param
     * @return
     */
    fun getDungeons(): List<Dungeon>? {
        val count = getOne(
            """SELECT COUNT(*) 
                                FROM sqlite_master 
                                WHERE type='table' 
                                AND name='dungeon_area'"""
        )
        if (!count.equals("1")) {
            val sqlString = """
                SELECT
                a.dungeon_area_id,
                a.dungeon_name,
                a.description,
                b.*
                FROM
                dungeon_area_data AS a 
                JOIN wave_group_data AS b ON a.wave_group_id=b.wave_group_id 
                ORDER BY a.dungeon_area_id DESC 
            """
            return getKotlinListByRaw(sqlString, Dungeon::class)
        }
        val sqlString = """
            SELECT
                a.dungeon_area_id 'dungeon_area_id',
                a.dungeon_name 'dungeon_name',
                a.description 'description',
                sp.mode 'mode',
                w.*
            FROM
                dungeon_area AS a
            JOIN dungeon_quest_data AS b ON a.dungeon_area_id = b.dungeon_area_id
            AND b.quest_type = 4
            JOIN dungeon_special_battle AS sp ON b.quest_id = sp.quest_id
            JOIN wave_group_data AS w ON sp.wave_group_id = w.wave_group_id
            UNION ALL
            SELECT
                a.dungeon_area_id,
                a.dungeon_name,
                a.description,
                0 AS 'mode',
                w.*
            FROM
                dungeon_area AS a
            JOIN dungeon_quest_data AS b ON a.dungeon_area_id = b.dungeon_area_id
            AND b.quest_type = 3
            JOIN wave_group_data AS w ON b.wave_group_id = w.wave_group_id
            ORDER BY
                a.dungeon_area_id DESC,
                sp.mode DESC
        """
        return getKotlinListByRaw(sqlString, Dungeon::class)
    }


    /***
     * SecretDungeonSchedules
     * @param
     * @return
     */
    fun getSecretDungeonPeriods(): List<SecretDungeonPeriod>? {
        val count = getOne(
            """SELECT COUNT(*) 
                                FROM sqlite_master 
                                WHERE type='table' 
                                AND name='secret_dungeon_schedule'"""
        )
        if (!count.equals("1")) {
            return null
        }
        val sqlString = """
            SELECT
                a.dungeon_name 'dungeon_name',
                a.description 'description',
                sch.*
            FROM dungeon_area AS a
            JOIN secret_dungeon_schedule AS sch ON a.dungeon_area_id = sch.dungeon_area_id
            ORDER BY
                a.dungeon_area_id DESC
        """
        return getKotlinListByRaw(sqlString, SecretDungeonPeriod::class)
    }

    /***
     * SecretDungeonWaves
     * @param
     * @return
     */
    fun getSecretDungeons(dungeonAreaId: Int): List<SecretDungeon>? {
        val count = getOne(
            """SELECT COUNT(*) 
                                FROM sqlite_master 
                                WHERE type='table' 
                                AND name='secret_dungeon_quest_data'"""
        )
        if (!count.equals("1")) {
            return null
        }
        val sqlString = """
            SELECT
                a.dungeon_area_id 'dungeon_area_id',
                b.difficulty 'difficulty',
                b.floor_num 'floor_num',
                w.*,
                sch.*
            FROM
                dungeon_area AS a
            JOIN secret_dungeon_quest_data AS b ON a.dungeon_area_id = b.dungeon_area_id
            AND (b.quest_type = 5 or b.quest_type = 3)
            JOIN wave_group_data AS w ON b.wave_group_id = w.wave_group_id
            JOIN secret_dungeon_schedule AS sch ON a.dungeon_area_id = sch.dungeon_area_id
            WHERE a.dungeon_area_id = $dungeonAreaId
            ORDER BY
                a.dungeon_area_id DESC,
                b.difficulty DESC,
                b.floor_num DESC
        """
        return getKotlinListByRaw(sqlString, SecretDungeon::class)
    }

    /***
     * Add Sekai Event Lists
     * @param
     * @return
     */
    fun getSekaiEvents(): List<SekaiEvent>? {
        val sqlString = """
            SELECT
            a.sekai_id,
            b.name,
            b.description,
            b.boss_time_from,
            b.boss_time_to,
            m.sekai_enemy_id
            FROM sekai_schedule AS a,
            sekai_top_data AS b
            LEFT JOIN sekai_boss_mode AS m ON b.sekai_boss_mode_id=m.sekai_boss_mode_id
            WHERE a.sekai_id=b.sekai_id AND b.boss_hp_from <> 0 
            ORDER BY b.id asc
        """
        return getKotlinListByRaw(sqlString, SekaiEvent::class)
    }

    /***
     * 获取 Sekai Enemy
     * @param
     * @return
     */
    fun getSekaiEnemy(enemyIdList: List<Int>): List<EnemyData>? {
        val sqlString = """
            SELECT 
            a.* 
            ,b.union_burst 
            ,b.union_burst_evolution 
            ,b.main_skill_1 
            ,b.main_skill_evolution_1 
            ,b.main_skill_2 
            ,b.main_skill_evolution_2 
            ,b.ex_skill_1 
            ,b.ex_skill_evolution_1 
            ,b.main_skill_3 
            ,b.main_skill_4 
            ,b.main_skill_5 
            ,b.main_skill_6 
            ,b.main_skill_7 
            ,b.main_skill_8 
            ,b.main_skill_9 
            ,b.main_skill_10 
            ,b.ex_skill_2 
            ,b.ex_skill_evolution_2 
            ,b.ex_skill_3 
            ,b.ex_skill_evolution_3 
            ,b.ex_skill_4 
            ,b.ex_skill_evolution_4 
            ,b.ex_skill_5 
            ,b.sp_skill_1 
            ,b.ex_skill_evolution_5 
            ,b.sp_skill_2 
            ,b.sp_skill_3 
            ,b.sp_skill_4 
            ,b.sp_skill_5 
            ,c.child_enemy_parameter_1 
            ,c.child_enemy_parameter_2 
            ,c.child_enemy_parameter_3 
            ,c.child_enemy_parameter_4 
            ,c.child_enemy_parameter_5 
            ,u.prefab_id 
            ,u.atk_type 
            ,u.normal_atk_cast_time
            ,u.search_area_width
            ,u.unit_name
            FROM 
            unit_skill_data b 
            ,sekai_enemy_parameter a 
            LEFT JOIN enemy_m_parts c ON a.sekai_enemy_id = c.enemy_id 
            LEFT JOIN unit_enemy_data u ON a.unit_id = u.unit_id 
            WHERE 
            a.unit_id = b.unit_id 
            AND a.sekai_enemy_id in ( ${enemyIdList.joinToString(", ")} )  
        """
        return getKotlinListByRaw(sqlString, EnemyData::class)
    }

    /***
     * 获取第一个 Sekai enemy
     * @param
     * @return
     */
    fun getSekaiEnemy(enemyId: Int): EnemyData? {
        return getSekaiEnemy(listOf(enemyId))?.firstOrNull()
    }

    fun getSpecialEventCount(): Int {
        return getOne(
            """
            SELECT COUNT(*) 'num'
            FROM sqlite_master 
            WHERE type = 'table' 
            AND name in ('legion_quest_data', 'kaiser_quest_data')
            """
        ).let {
            it!!.toInt()
        }
    }

    fun getKaiserEvent(): List<SpecialEvent>? {
        val sqlString = """
            SELECT
            a.kaiser_boss_id 'boss_id',
            * FROM kaiser_quest_data as a
            join wave_group_data as b on a.wave_group_id=b.wave_group_id
            WHERE map_type = 1
        """
        return getKotlinListByRaw(sqlString, SpecialEvent::class)
    }

    fun getKaiserSpecialBossGuess(): Int {
        val sqlString = """
            SELECT
            kaiser_boss_id 'boss_id',
            * FROM kaiser_quest_data
            WHERE map_type = 2
        """
        val event = getKotlinListByRaw(sqlString, SpecialEvent::class)
        return if (event.isNullOrEmpty()) 0 else event[0].bossId
    }

    fun getKaiserSpecial(): List<SpecialEventBoss>? {
        val sqlString = """
            SELECT
            * FROM kaiser_special_battle as a
            join wave_group_data as b on a.wave_group_id=b.wave_group_id
        """
        return getKotlinListByRaw(sqlString, SpecialEventBoss::class)
    }

    fun getKaiserRestriction(group: Int): List<Restriction>? {
        val sqlString = """
            SELECT * FROM kaiser_restriction_group
            WHERE restriction_group_id = $group
        """
        return getKotlinListByRaw(sqlString, Restriction::class)
    }

    fun getLegionEvent(): List<SpecialEvent>? {
        val sqlString = """
            SELECT
            a.legion_boss_id 'boss_id',
            * FROM legion_quest_data as a
            join wave_group_data as b on a.wave_group_id=b.wave_group_id
            WHERE map_type = 1
        """
        return getKotlinListByRaw(sqlString, SpecialEvent::class)
    }

    fun getLegionSpecialBossGuess(): Int {
        val sqlString = """
            SELECT
            legion_boss_id 'boss_id',
            * FROM legion_quest_data
            WHERE map_type = 2
        """
        val event = getKotlinListByRaw(sqlString, SpecialEvent::class)
        return if (event.isNullOrEmpty()) 0 else event[0].bossId
    }

    fun getLegionSpecial(): List<SpecialEventBoss>? {
        val sqlString = """
            SELECT
            * FROM legion_special_battle as a
            join wave_group_data as b on a.wave_group_id=b.wave_group_id
        """
        return getKotlinListByRaw(sqlString, SpecialEventBoss::class)
    }

    fun getLegionEffect(bossId: Int): List<LegionEffectUnit>? {
        val sqlString = """
            SELECT * FROM legion_effective_unit
            WHERE legion_boss_id = $bossId
        """
        return getKotlinListByRaw(sqlString, LegionEffectUnit::class)
    }

    /***
     * Quest Area
     */
    fun getQuestAreas(): List<QuestArea>? {
        val sqlString = "SELECT * FROM quest_area_data WHERE area_id < 14000 OR area_id BETWEEN ${Quest.EXPLORATION_AREA_ID} AND 21999"
        return getKotlinListByRaw(sqlString, QuestArea::class)
    }

    /***
     * Get the bosses of Shiori events. Waves and enemies are in wave_group_data and enemy_parameter, like Hatsune
     */
    fun getShioriBosses(eventId: Int): List<HatsuneBoss> {
        if (!tableExists("shiori_boss")) return emptyList()
        return getKotlinListByRaw(
            "SELECT * FROM shiori_boss WHERE event_id = $eventId ORDER BY boss_id", HatsuneBoss::class
        ).orEmpty()
    }

    fun getShioriItem(eventId: Int): List<HatsuneItem> {
        if (!tableExists("shiori_item")) return emptyList()
        return getKotlinListByRaw("SELECT * FROM shiori_item WHERE event_id = $eventId", HatsuneItem::class).orEmpty()
    }

    /***
     * Get the bosses of Seven events, one entry per mode for SPECIAL
     */
    fun getSevenBosses(eventId: Int): List<SevenBoss> {
        if (!tableExists("seven_boss_data") || !tableExists("seven_special_battle_detail")) return emptyList()
        val sqlString = """
            SELECT a.quest_id, a.quest_name, IFNULL(b.mode, 0) AS mode,
                IFNULL(b.wave_group_id, a.wave_group_id) AS wave_group_id
            FROM seven_boss_data AS a LEFT JOIN seven_special_battle_detail AS b ON a.quest_id = b.quest_id
            WHERE a.event_id = $eventId
            ORDER BY a.quest_id, b.mode
        """
        return getKotlinListByRaw(sqlString, SevenBoss::class).orEmpty()
    }

    /***
     * 获取所有Quest
     */
    fun getQuests(): List<Quest>? {
        val sqlString = """
            SELECT * FROM quest_data
            WHERE area_id < 14000 OR area_id >= ${Quest.EXPLORATION_AREA_ID}
            ORDER BY daily_limit ASC, quest_id DESC
        """
        val quests = getKotlinListByRaw(sqlString, Quest::class) ?: return null
        if (!tableExists("training_quest_data")) return quests
        val trainingSql = "SELECT * FROM training_quest_data ORDER BY quest_id DESC"
        return quests + getKotlinListByRaw(trainingSql, Quest::class).orEmpty()
    }

    /***
     * 获取掉落奖励
     */
    fun getEnemyRewardData(dropRewardIdList: List<Int>): List<EnemyRewardData>? {
        val sqlString = """
            SELECT * 
            FROM enemy_reward_data 
            WHERE drop_reward_id IN ( ${dropRewardIdList.joinToString(", ")} ) 
        """
        return getKotlinListByRaw(sqlString, EnemyRewardData::class)
    }

    /***
     * 获取campaign日程
     */
    fun getCampaignSchedule(nowTimeString: String?): List<CampaignSchedule>? {
        var sqlString = " SELECT * FROM campaign_schedule WHERE id < 5000"
        nowTimeString?.let {
            sqlString += " AND end_time > '$it' "
        }
        return getKotlinListByRaw(sqlString, CampaignSchedule::class)
    }

    /***
     * 获取free gacha日程
     */
    fun getFreeGachaSchedule(nowTimeString: String?): List<ScheduleFreeGacha>? {
        var sqlString = " SELECT * FROM campaign_freegacha "
        nowTimeString?.let {
            sqlString += " WHERE end_time > '$it' "
        }
        return getKotlinListByRaw(sqlString, ScheduleFreeGacha::class)
    }

    fun getGachaSchedule(nowTimeString: String?): List<GachaData>? {
        var sqlString = """ 
            SELECT * FROM gacha_data WHERE gacha_id > 30000 AND gacha_id NOT BETWEEN 60000 AND 70000 AND gacha_id NOT BETWEEN 90000 AND 100000 AND gacha_id NOT BETWEEN 120000 AND 130000 
            """
        nowTimeString?.let {
            sqlString += " AND end_time > '$it' "
        }
        return getKotlinListByRaw(sqlString, GachaData::class)
    }

    fun getGachaExchangeLineup(exchangeId: Int): List<GachaExchangeLineup>? {
        val sqlString = """
            SELECT *
            FROM gacha_exchange_lineup
            WHERE exchange_id = $exchangeId
        """
        return getKotlinListByRaw(sqlString, GachaExchangeLineup::class)
    }

    /***
     * Get the pickup characters
     */
    fun getGachaPickup(pickupId: Int): List<GachaPickup> {
        val sqlString = """
            SELECT reward_id, priority, name
            FROM gacha_pickup
            WHERE id = $pickupId
            AND reward_type = 1
            ORDER BY priority
        """
        return getKotlinListByRaw(sqlString, GachaPickup::class).orEmpty()
    }

    /***
     * 获取露娜塔日程
     */
    fun getSecretDungeonSchedule(nowTimeString: String?): List<SecretDungeonPeriod>? {
        var sqlString = " SELECT * FROM secret_dungeon_schedule "
        nowTimeString?.let {
            sqlString += " WHERE end_time > '$it' "
        }
        return getKotlinListByRaw(sqlString, SecretDungeonPeriod::class)
    }

    /***
     * 获取hatsune日程
     */
    fun getHatsuneSchedule(nowTimeString: String?, includeUntitled: Boolean = false): List<HatsuneSchedule>? {
        var sqlString = """
            SELECT a.*, IFNULL(b.title, '') AS title
            FROM hatsune_schedule AS a ${if (includeUntitled) "LEFT" else ""} JOIN event_story_data AS b ON a.event_id = b.value
            """
        nowTimeString?.let {
            sqlString += " WHERE a.end_time > '$it' "
        }
        sqlString += " ORDER BY a.event_id DESC "
        return getKotlinListByRaw(sqlString, HatsuneSchedule::class)
    }

    /***
     * Get the shiori schedule, without always-open events
     */
    fun getShioriSchedule(includeAlwaysOpen: Boolean = false): List<HatsuneSchedule> {
        if (!tableExists("shiori_event_list")) return emptyList()
        val sqlString = """
            SELECT a.event_id, a.original_event_id, a.start_time AS teaser_time, a.start_time, a.end_time, b.title
            FROM shiori_event_list AS a JOIN event_story_data AS b ON a.event_id = b.value
            ${if (includeAlwaysOpen) "" else "WHERE CAST(substr(a.end_time, 1, 4) AS INTEGER) < ${EventSchedule.ALWAYS_OPEN_YEAR}"}
        """
        return getKotlinListByRaw(sqlString, HatsuneSchedule::class).orEmpty()
    }

    /***
     * Get the seven schedule. Some banner units are story-only copies without an icon,
     * so the playable unit with the same name is used
     */
    fun getSevenSchedule(): List<HatsuneSchedule> {
        if (!tableExists("seven_schedule") || !tableExists("seven_event_setting")) return emptyList()
        val sqlString = """
            SELECT a.*, b.title, COALESCE((
                SELECT MAX(r.unit_id) FROM unit_data AS u
                JOIN unit_data AS p ON p.unit_name = u.unit_name
                JOIN unit_rarity AS r ON r.unit_id = p.unit_id
                WHERE u.unit_id = b.banner_unit_id
            ), b.banner_unit_id) AS banner_unit_id
            FROM seven_schedule AS a JOIN seven_event_setting AS b ON a.event_id = b.event_id
        """
        return getKotlinListByRaw(sqlString, HatsuneSchedule::class).orEmpty()
    }

    /***
     * 获取hatsune一般boss数据
     */
    fun getHatsuneBattle(eventId: Int): List<HatsuneBoss>? {
        val sqlString = """
            SELECT
            a.*
            FROM
            hatsune_boss a
            WHERE
            event_id = $eventId 
            AND area_id <> 0 
        """
        return getKotlinListByRaw(sqlString, HatsuneBoss::class)
    }

    /***
     * 获取hatsune SP boss数据
     */
    fun getHatsuneSP(eventId: Int): List<HatsuneSpecialBattle>? {
        val sqlString = """
            SELECT
            a.*
            FROM hatsune_special_battle a
            WHERE event_id = $eventId
        """
        return getKotlinListByRaw(sqlString, HatsuneSpecialBattle::class)
    }

    /***
     * 获取hatsune Item数据
     */
    fun getHatsuneItem(eventId: Int): List<HatsuneItem>? {
        val sqlString = """
            SELECT
            a.*
            FROM hatsune_item a
            WHERE event_id = $eventId
        """
        return getKotlinListByRaw(sqlString, HatsuneItem::class)
    }

    fun getSrtPanel(): List<SrtPanelData>? {
        val sqlString = "SELECT * FROM srt_panel ORDER BY panel_id, reading_id ASC"
        return getKotlinListByRaw(sqlString, SrtPanelData::class)
    }

    /***
     * 获取露娜塔日程
     */
    fun getTowerSchedule(nowTimeString: String?): List<TowerSchedule>? {
        var sqlString = " SELECT * FROM tower_schedule "
        nowTimeString?.let {
            sqlString += " WHERE end_time > '$it' "
        }
        return getKotlinListByRaw(sqlString, TowerSchedule::class)
    }

    /***
     * Get Tower Area
     */
    fun getTowerArea(): List<TowerArea>? {
        val sqlString = """
            SELECT
            a.tower_area_id,
            a.max_floor_num,
            a.cloister_quest_id,
            b.tower_ex_quest_id,
            b.wave_group_id,
            c.start_time
            FROM
            tower_area_data a,
            tower_ex_quest_data b
            LEFT JOIN tower_schedule c ON a.tower_area_id = c.max_tower_area_id
            WHERE a.tower_area_id = b.tower_area_id
        """
        return getKotlinListByRaw(sqlString, TowerArea::class)
    }

    /***
     * Get Tower Area
     */
    fun getTowerWave(waveGroupList: List<Int>): List<TowerWave>? {
        val sqlString = """
            SELECT
            a.*
            FROM
            tower_wave_group_data a
            WHERE wave_group_id IN ( ${waveGroupList.joinToString(", ")} ) 
        """
        return getKotlinListByRaw(sqlString, TowerWave::class)
    }

    /***
     * Tower Enemy List
     * @param
     * @return
     */
    fun getTowerEnemy(enemyIdList: List<Int>): List<EnemyData>? {
        return getEnemyFrom("tower_enemy_parameter", enemyIdList)
    }

    /***
     * Get Tower Boss
     */

    fun getTowerEnemyBoss(start: Int, end: Int): Int {
        return getOne(
            """
                SELECT
                a.unit_id
                FROM tower_enemy_parameter a
                WHERE a.enemy_id >= $start AND a.enemy_id < $end
                ORDER BY a.hp DESC LIMIT 1
                """
        )?.toInt() ?: 0
    }

    /***
     * Get Tower Cloister
     */
    fun getTowerCloister(id: Int): TowerCloister? {
        val sqlString = """
            SELECT
            a.*
            FROM
            tower_cloister_quest_data a
            WHERE a.tower_cloister_quest_id = $id
        """
        return getKotlinListByRaw(sqlString, TowerCloister::class)?.firstOrNull()
    }

    fun getAbyssSchedule(nowTimeString: String?): List<AbyssSchedule>? {
        var sqlString = " SELECT * FROM abyss_schedule "
        nowTimeString?.let {
            sqlString += " WHERE end_time > '$it' "
        }
        return getKotlinListByRaw(sqlString, AbyssSchedule::class)
    }

    fun getDomeSchedule(nowTimeString: String?): List<DomeSchedule>? {
        var sqlString = " SELECT * FROM dome_schedule_data "
        nowTimeString?.let {
            sqlString += " WHERE end_time > '$it' "
        }
        return getKotlinListByRaw(sqlString, DomeSchedule::class)
    }

    fun getTDFSchedule(nowTimeString: String?): List<TDFSchedule>? {
        var sqlString = " SELECT * FROM tdf_schedule "
        nowTimeString?.let {
            sqlString += " WHERE end_time > '$it' "
        }
        return getKotlinListByRaw(sqlString, TDFSchedule::class)
    }

    /***
     * 获取装备碎片
     */
    fun getEquipmentPiece(): List<EquipmentPiece>? {
        val sqlString = """
            SELECT 
            a.*, 
            b.equipment_id 'crafted'
            FROM equipment_data as a
            LEFT JOIN equipment_craft as b on a.equipment_id = b.condition_equipment_id_1 
            WHERE a.equipment_id >= 113000
        """
        return getKotlinListByRaw(sqlString, EquipmentPiece::class)
    }

    fun getEquipmentPiece(pieceId: Int): EquipmentPiece? {
        val sqlString = """
            SELECT 
            a.*, 
            b.equipment_id 'crafted'
            FROM equipment_data as a
            LEFT JOIN equipment_craft as b on a.equipment_id = b.condition_equipment_id_1 
            WHERE a.equipment_id = $pieceId
        """
        return getKotlinListByRaw(sqlString, EquipmentPiece::class)?.firstOrNull()
    }

    fun getUnitCoefficient(): UnitCoefficient? {
        val sqlString = "SELECT * FROM unit_status_coefficient"
        return getKotlinListByRaw(sqlString, UnitCoefficient::class)?.firstOrNull()
    }

    /***
     * 获取异常状态map
     * @param
     * @return
     */
    val ailmentMap: Map<Int, String>?
        get() = getIntStringMap(
            "SELECT * FROM ailment_data ",
            "ailment_id",
            "ailment_name"
        )

    val maxCharaLevel: Int
        get() {
            return try {
                if (UserSettings.get().exceedMaxLevels)
                    getOne("SELECT max(team_level) FROM experience_team")?.toInt()?.plus(10) ?: 0
                else
                    getOne("SELECT max(team_level) FROM experience_team")?.toInt() ?: 0
            } catch (e: Exception) {
                0
            }
        }

    val maxCharaRank: Int
        get() {
            return try {
                getOne("SELECT max(promotion_level) FROM unit_promotion")?.toInt() ?: 0
            } catch (e: Exception) {
                0
            }
        }

    val maxUniqueEquipmentLevel: Int
        get() {
            return try {
                if (UserSettings.get().exceedMaxLevels && UserSettings.get().getUserServer() != "jp")
                    maxCharaContentsLevel / 10 * 10
                else
                    getOne("SELECT max(enhance_level) FROM unique_equipment_enhance_data")?.toInt() ?: 0
            } catch (e: Exception) {
                0
            }
        }

    val maxEnemyLevel: Int
        get() {
            return try {
                getOne("SELECT MAX(level) FROM enemy_parameter")?.toInt() ?: 0
            } catch (e: Exception) {
                0
            }
        }

    private fun area2Level(area: Int): Int {
        // ref: 8 - 7/5(80) | 9 - 8/3(85) | 10 - 8/5(90) | 11 - 9/3(95) | 12 - 9/5(100) | 13 - 10/3(102)...
        // ref: 22 - 13/3(127) | 23 - 13/4(130) | 24 - 13/5(133) | 25 - 14/3(136)
        return when (area) {
            in 0..8 -> 80
            in 9..12 -> 40 + area * 5
            in 13..14 -> 63 + area * 3
            in 15..16 -> 62 + area * 3
            in 17..57 -> 61 + area * 3
            else -> if (!isAreaEnd(area)) {
                area * 6 - 113
            } else {
                area * 6 - 110
            }
        }
    }

    private fun area2Rank(area: Int): Int {
        // ref: 8 - 7/5(80) | 9 - 8/3(85) | 10 - 8/5(90) | 11 - 9/3(95) | 12 - 9/5(100) | 13 - 10/3(102)...
        // ref: 22 - 13/3(127) | 23 - 13/4(130) | 24 - 13/5(133) | 25 - 14/3(136)
        val areaEndValue = if (!isAreaEnd(area))
            -1
        else
            0
        return when (area) {
            in 0..8 -> 7
            in 9..12 -> ceil(area.toDouble() / 2.0).toInt() + 3
            in 13..57 -> ceil(area.toDouble() / 3.0).toInt() + 5
            else -> ceil((area.toDouble() * 2 + areaEndValue) / 3.0).toInt() - 14
        }
    }

    private fun area2Equipment(area: Int): Int {
        // ref: 8 - 7/5(80) | 9 - 8/3(85) | 10 - 8/5(90) | 11 - 9/3(95) | 12 - 9/5(100) | 13 - 10/3(102)...
        // ref: 22 - 13/3(127) | 23 - 13/4(130) | 24 - 13/5(133) | 25 - 14/3(136)
        val areaEndValue = if (!isAreaEnd(area))
            1
        else
            2
        return when (area) {
            in 0..8 -> 5
            in 9..12 -> (area + 1).rem(2).times(2) + 3
            in 13..57 -> (area + 2).rem(3) + 3
            else -> (area * 2 + areaEndValue).rem(3) + 3
        }
    }

    val areaTimeMap: Map<Int, String>
        get() {
            val formatter = DateTimeFormatter.ofPattern(I18N.getString(R.string.db_date_format))
            var sqlString = "SELECT substr(area_id, 4, 2) 'area', start_time FROM quest_area_data "
            sqlString += "WHERE area_id < 12000 AND start_time > '" + LocalDateTime.now().format(formatter) + "' "
            sqlString += "AND start_time < '2040/12/31 0:00:00'" // for error handling of chinese server
            sqlString += "ORDER BY area ASC"

            val sqlMap = mutableMapOf<Int, String>()
            sqlMap[maxCharaContentArea] = LocalDateTime.now().format(formatter)
            try {
                getIntStringMap(sqlString, "area", "start_time")?.let { sqlMap.putAll(it) }
            } catch (e: Exception) {
                //
            }

            return sqlMap.toMap()
        }

    val areaLevelMap: Map<Int, Int>
        get() {
            val areaToLevel = mutableMapOf<Int, Int>()
            for (i in maxCharaContentArea..maxArea) {
                areaToLevel[i] = area2Level(i)
            }
            return areaToLevel.toMap()
        }

    val areaRankMap: Map<Int, Int>
        get() {
            val areaToRank = mutableMapOf<Int, Int>()
            for (i in maxCharaContentArea..maxArea) {
                areaToRank[i] = area2Rank(i)
            }
            return areaToRank.toMap()
        }

    val areaEquipmentMap: Map<Int, Int>
        get() {
            val areaToEquipmentNumber = mutableMapOf<Int, Int>()
            for (i in maxCharaContentArea..maxArea) {
                areaToEquipmentNumber[i] = area2Equipment(i)
            }
            return areaToEquipmentNumber.toMap()
        }

    val maxArea: Int
        get() {
            var sqlString = "SELECT max(area_id) FROM quest_area_data WHERE area_id < 12000 "
            sqlString += "AND start_time < '2040/12/31 0:00:00'" // for error handling of chinese server

            return try {
                getOne(sqlString)?.toInt()?.rem(100) ?: 0
            } catch (e: Exception) {
                0
            }
        }

    private fun isAreaEnd(area: Int): Boolean {
        return getOne(
            """
            SELECT count(*) 
            FROM quest_condition_data 
            WHERE condition_quest_id_1 = 99999999 
            and quest_id / 1000 = 11000+$area
        """
        ).equals("0")
    }

    val maxCharaContentArea: Int
        get() {
            val formatter = DateTimeFormatter.ofPattern(I18N.getString(R.string.db_date_format))
            var sqlString = "SELECT max(area_id) FROM quest_area_data "
            sqlString += "WHERE area_id < 12000 AND start_time < '" + LocalDateTime.now()
                .format(formatter) + "'"

            return try {
                getOne(sqlString)?.toInt()?.rem(100) ?: 0
            } catch (e: Exception) {
                0
            }
        }

    val maxCharaContentsLevel: Int
        get() {
            return try {
                if (UserSettings.get().exceedMaxLevels && UserSettings.get().getUserServer() != "jp")
                    area2Level(maxCharaContentArea) + 36
                else
                    area2Level(maxCharaContentArea) + 10
            } catch (e: Exception) {
                maxCharaLevel
            }
        }

    val maxCharaContentsRank: Int
        get() {
            return try {
                area2Rank(maxCharaContentArea)
            } catch (e: Exception) {
                maxCharaRank
            }
        }

    val maxRank: Int
        get() {
            return area2Rank(maxArea)
        }

    val maxCharaContentsEquipment: Int
        get() {
            return try {
                area2Equipment(maxCharaContentArea)
            } catch (e: Exception) {
                3
            }
        }

    /***
     * 随机生成16位随机英数字符串
     * @return
     */
    val randomId: String
        get() {
            val str = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
            val random = Random()
            val sb = StringBuffer()
            for (i in 0..15) {
                val number = random.nextInt(36)
                sb.append(str[number])
            }
            return sb.toString()
        }
}