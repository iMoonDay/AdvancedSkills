package com.imoonday.advskills_re.util

import net.sourceforge.pinyin4j.*
import net.sourceforge.pinyin4j.format.*
import net.sourceforge.pinyin4j.format.exception.*

object ChineseUtils {

    @JvmStatic
    fun toFirstChar(chinese: String): String {
        if (chinese.isEmpty()) return chinese
        val pinyinStr = StringBuilder()
        val newChar = chinese.toCharArray() //转为单个字符
        val defaultFormat = HanyuPinyinOutputFormat()
        defaultFormat.caseType = HanyuPinyinCaseType.LOWERCASE
        defaultFormat.toneType = HanyuPinyinToneType.WITHOUT_TONE
        for (c in newChar) {
            if (c.code > 128) {
                try {
                    pinyinStr.append(PinyinHelper.toHanyuPinyinStringArray(c, defaultFormat)[0][0])
                } catch (e: BadHanyuPinyinOutputFormatCombination) {
                    e.printStackTrace()
                }
            } else {
                pinyinStr.append(c)
            }
        }
        return pinyinStr.toString()
    }

    @JvmStatic
    fun toPinyin(chinese: String): String {
        if (chinese.isEmpty()) return chinese
        val pinyinStr = StringBuilder()
        val newChar = chinese.toCharArray()
        val defaultFormat = HanyuPinyinOutputFormat()
        defaultFormat.caseType = HanyuPinyinCaseType.LOWERCASE
        defaultFormat.toneType = HanyuPinyinToneType.WITHOUT_TONE
        for (c in newChar) {
            if (c.code > 128) {
                try {
                    pinyinStr.append(PinyinHelper.toHanyuPinyinStringArray(c, defaultFormat)[0])
                } catch (e: BadHanyuPinyinOutputFormatCombination) {
                    e.printStackTrace()
                }
            } else {
                pinyinStr.append(c)
            }
        }
        return pinyinStr.toString()
    }
}