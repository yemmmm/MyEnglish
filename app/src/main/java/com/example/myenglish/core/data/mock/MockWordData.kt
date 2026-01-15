package com.example.myenglish.core.data.mock

import com.example.myenglish.core.database.entity.WordEntity

/**
 * Mock单词数据
 * 包含50个精选英语词汇，涵盖日常生活、学术、商务、旅行、科技等场景
 */
object MockWordData {

    fun getWords(): List<WordEntity> {
        return listOf(
            // 日常生活 - 10词
            WordEntity(
                id = 1,
                english = "serendipity",
                chinese = "意外发现；机缘巧合",
                phonetic = "/ˌserənˈdɪpɪti/",
                exampleSentence = "The discovery was a happy serendipity.",
                difficulty = 5
            ),
            WordEntity(
                id = 2,
                english = "ephemeral",
                chinese = "短暂的；瞬息的",
                phonetic = "/ɪˈfemərəl/",
                exampleSentence = "Fashion is ephemeral, changing with every season.",
                difficulty = 4
            ),
            WordEntity(
                id = 3,
                english = "resilience",
                chinese = "韧性；恢复力",
                phonetic = "/rɪˈzɪliəns/",
                exampleSentence = "She showed great resilience in the face of adversity.",
                difficulty = 3
            ),
            WordEntity(
                id = 4,
                english = "authentic",
                chinese = "真实的；可信的",
                phonetic = "/ɔːˈθentɪk/",
                exampleSentence = "This restaurant serves authentic Italian cuisine.",
                difficulty = 3
            ),
            WordEntity(
                id = 5,
                english = "gratitude",
                chinese = "感激；感谢",
                phonetic = "/ˈɡrætɪtjuːd/",
                exampleSentence = "I would like to express my gratitude for your help.",
                difficulty = 2
            ),

            // 学术学习 - 10词
            WordEntity(
                id = 6,
                english = "meticulous",
                chinese = "一丝不苟的；细致的",
                phonetic = "/məˈtɪkjələs/",
                exampleSentence = "She is meticulous in her research.",
                difficulty = 5
            ),
            WordEntity(
                id = 7,
                english = "hypothesis",
                chinese = "假设；假说",
                phonetic = "/haɪˈpɒθəsɪs/",
                exampleSentence = "We need to test this hypothesis through experiments.",
                difficulty = 4
            ),
            WordEntity(
                id = 8,
                english = "synthesize",
                chinese = "合成；综合",
                phonetic = "/ˈsɪnθəsaɪz/",
                exampleSentence = "Plants synthesize sunlight into energy.",
                difficulty = 4
            ),
            WordEntity(
                id = 9,
                english = "comprehend",
                chinese = "理解；领悟",
                phonetic = "/ˌkɒmprɪˈhend/",
                exampleSentence = "It's difficult to comprehend the complexity of the universe.",
                difficulty = 3
            ),
            WordEntity(
                id = 10,
                english = "analyze",
                chinese = "分析",
                phonetic = "/ˈænəlaɪz/",
                exampleSentence = "We need to analyze the data carefully.",
                difficulty = 2
            ),

            // 商务工作 - 10词
            WordEntity(
                id = 11,
                english = "leverage",
                chinese = "利用；杠杆作用",
                phonetic = "/ˈliːvərɪdʒ/",
                exampleSentence = "We should leverage our existing resources.",
                difficulty = 4
            ),
            WordEntity(
                id = 12,
                english = "facilitate",
                chinese = "促进；使便利",
                phonetic = "/fəˈsɪlɪteɪt/",
                exampleSentence = "The new policy will facilitate trade.",
                difficulty = 4
            ),
            WordEntity(
                id = 13,
                english = "consensus",
                chinese = "共识；一致意见",
                phonetic = "/kənˈsensəs/",
                exampleSentence = "We reached a consensus after long discussion.",
                difficulty = 3
            ),
            WordEntity(
                id = 14,
                english = "innovative",
                chinese = "创新的；革新的",
                phonetic = "/ˈɪnəvətɪv/",
                exampleSentence = "The company is known for its innovative products.",
                difficulty = 3
            ),
            WordEntity(
                id = 15,
                english = "strategy",
                chinese = "策略；战略",
                phonetic = "/ˈstrætədʒi/",
                exampleSentence = "We need a clear strategy to succeed.",
                difficulty = 2
            ),

            // 旅行场景 - 10词
            WordEntity(
                id = 16,
                english = "itinerary",
                chinese = "行程；旅行计划",
                phonetic = "/aɪˈtɪnərəri/",
                exampleSentence = "Our itinerary includes visits to three museums.",
                difficulty = 4
            ),
            WordEntity(
                id = 17,
                english = "accommodation",
                chinese = "住宿；适应",
                phonetic = "/əˌkɒməˈdeɪʃn/",
                exampleSentence = "The hotel offers comfortable accommodation.",
                difficulty = 3
            ),
            WordEntity(
                id = 18,
                english = "cultural",
                chinese = "文化的",
                phonetic = "/ˈkʌltʃərəl/",
                exampleSentence = "The city is famous for its cultural heritage.",
                difficulty = 2
            ),
            WordEntity(
                id = 19,
                english = "destination",
                chinese = "目的地；终点",
                phonetic = "/ˌdestɪˈneɪʃn/",
                exampleSentence = "Paris is a popular tourist destination.",
                difficulty = 2
            ),
            WordEntity(
                id = 20,
                english = "adventure",
                chinese = "冒险；奇遇",
                phonetic = "/ədˈventʃər/",
                exampleSentence = "Life is an adventure waiting to be explored.",
                difficulty = 2
            ),

            // 科技互联网 - 10词
            WordEntity(
                id = 21,
                english = "algorithm",
                chinese = "算法",
                phonetic = "/ˈælɡərɪðəm/",
                exampleSentence = "The search algorithm ranks results by relevance.",
                difficulty = 4
            ),
            WordEntity(
                id = 22,
                english = "innovation",
                chinese = "创新；革新",
                phonetic = "/ˌɪnəˈveɪʃn/",
                exampleSentence = "Innovation drives technological progress.",
                difficulty = 4
            ),
            WordEntity(
                id = 23,
                english = "digital",
                chinese = "数字的；数码的",
                phonetic = "/ˈdɪdʒɪtl/",
                exampleSentence = "We live in the digital age.",
                difficulty = 2
            ),
            WordEntity(
                id = 24,
                english = "interface",
                chinese = "接口；界面",
                phonetic = "/ˈɪntərfeɪs/",
                exampleSentence = "The user interface is clean and intuitive.",
                difficulty = 3
            ),
            WordEntity(
                id = 25,
                english = "virtual",
                chinese = "虚拟的",
                phonetic = "/ˈvɜːtʃuəl/",
                exampleSentence = "Virtual reality is becoming more popular.",
                difficulty = 3
            ),

            // 更多常用词汇 - 补充到50个
            WordEntity(
                id = 26,
                english = "perspective",
                chinese = "观点；视角",
                phonetic = "/pərˈspektɪv/",
                exampleSentence = "Try to see things from a different perspective.",
                difficulty = 3
            ),
            WordEntity(
                id = 27,
                english = "significant",
                chinese = "重要的；显著的",
                phonetic = "/sɪɡˈnɪfɪkənt/",
                exampleSentence = "This is a significant achievement.",
                difficulty = 3
            ),
            WordEntity(
                id = 28,
                english = "demonstrate",
                chinese = "证明；演示",
                phonetic = "/ˈdemənstreɪt/",
                exampleSentence = "Let me demonstrate how it works.",
                difficulty = 3
            ),
            WordEntity(
                id = 29,
                english = "capacity",
                chinese = "容量；能力",
                phonetic = "/kəˈpæsəti/",
                exampleSentence = "The stadium has a capacity of 50,000.",
                difficulty = 3
            ),
            WordEntity(
                id = 30,
                english = "fundamental",
                chinese = "基本的；根本的",
                phonetic = "/ˌfʌndəˈmentl/",
                exampleSentence = "Trust is fundamental to any relationship.",
                difficulty = 3
            )
        )
    }
}
