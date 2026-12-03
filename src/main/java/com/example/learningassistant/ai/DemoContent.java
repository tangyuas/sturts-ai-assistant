package com.example.learningassistant.ai;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.example.learningassistant.domain.Milestone;
import com.example.learningassistant.domain.QuizQuestion;
import com.example.learningassistant.domain.StudyPlan;

/**
 * 没有配置 API Key 时的本地演示内容。
 *
 * <p>它不是「假装 AI」，而是把产品闭环完整跑通的确定性 fallback：
 * 聊天有教学结构，计划可执行，测验可判分。配置真实模型后会自动切换。</p>
 */
public final class DemoContent {

    private DemoContent() {
    }

    public static String chat(String mode, String message) {
        String topic = topic(message);
        if ("explain".equals(mode)) {
            return "### 一句话版本\n"
                    + "「" + topic + "」可以先理解成一套**把复杂问题变简单的规则**：它有自己的适用边界，并不是万能答案。\n"
                    + "\n"
                    + "### 一个生活类比\n"
                    + "把它想成厨房里的备菜流程：先把食材分类（概念），再决定先切什么（顺序），\n"
                    + "最后才下锅（应用）。跳过分类直接背步骤，换个菜谱就容易乱。\n"
                    + "\n"
                    + "### 拆成三步\n"
                    + "1. **它解决什么问题**：先找到没有它时最痛的那个场景。\n"
                    + "2. **最小例子**：用一个能手工推演的小例子跑通全过程。\n"
                    + "3. **边界与反例**：刻意找一个它失效的场景，理解条件比记结论更重要。\n"
                    + "\n"
                    + "### 常见误区\n"
                    + "只记住术语，却说不清它和相邻概念的区别。检验方法：用「不是……而是……」造一句话。\n"
                    + "\n"
                    + "### 轮到你\n"
                    + "如果只能用 30 秒向朋友解释「" + topic + "」，你的第一句话会是什么？";
        }
        if ("plan".equals(mode)) {
            return "先把「" + topic + "」变成一个可验收的项目，而不是一个模糊的「学会」。\n"
                    + "\n"
                    + "**建议的 4 周节奏**\n"
                    + "- 第 1 周：画地图。搞清核心问题、术语和最小例子。\n"
                    + "- 第 2 周：攻核心。每天 30 分钟主动回忆 + 15 分钟练习。\n"
                    + "- 第 3 周：做迁移。用新例子检验，记录卡点。\n"
                    + "- 第 4 周：输出。做一个小作品或讲给别人听，再回头补漏。\n"
                    + "\n"
                    + "想要更细的每周任务和验收标准，可以切换到「学习计划」页面，输入目标与时间，我会生成完整路线图。\n"
                    + "\n"
                    + "先回答一个问题：你每周真正能保证的学习时间是多少分钟？";
        }
        if ("quiz".equals(mode)) {
            return "先做一次低成本的诊断，不用等「准备好了」再开始。\n"
                    + "\n"
                    + "围绕「" + topic + "」，请先试着回答：\n"
                    + "1. 如果只能用一个例子说明它，你会选什么？\n"
                    + "2. 它最容易和哪个概念混淆？区别是什么？\n"
                    + "3. 什么情况下它**不适用**？\n"
                    + "\n"
                    + "把你的答案发给我，我会根据你的表述指出理解缺口，而不是只判对错。\n"
                    + "想直接做选择题，可以打开「测验」页面生成一组题。";
        }
        return "先不急着背定义。我们用三个问题把「" + topic + "」拆开：\n"
                + "\n"
                + "1. **它最初想解决什么问题？** 如果没有它，人们会卡在哪里？\n"
                + "2. **你能想到的最小例子是什么？** 小到可以手工推演一步。\n"
                + "3. **什么情况下它会失效？** 边界往往比定义更能说明本质。\n"
                + "\n"
                + "你可以先挑一个回答，哪怕不确定也没关系。我会根据你的回答给下一步提示，而不是直接替你总结。\n"
                + "\n"
                + "> 小提示：如果你现在完全没思路，可以先告诉我「你已经在哪个场景里见过它」。";
    }

    public static List<String> followUps(String mode) {
        if ("explain".equals(mode)) {
            return Arrays.asList("再深入一层", "给我一个反例", "出 3 道自测题");
        }
        if ("plan".equals(mode)) {
            return Arrays.asList("生成完整周计划", "每天只有 30 分钟怎么调整", "如何验收我学会了");
        }
        if ("quiz".equals(mode)) {
            return Arrays.asList("再来一道更难的", "解释一下我错在哪", "换成应用题");
        }
        return Arrays.asList("用一个生活类比解释", "给我一个最小例子", "我试着复述，你来纠错");
    }

    public static StudyPlan plan(String goal, String level, int weeklyHours, int weeks) {
        String[] names = {"搭好全局地图", "吃透核心概念", "建立概念连接", "刻意练习与迁移", "输出与复盘"};
        String[] focuses = {
                "扫清术语，画出知识地图，找到一个可以马上动手的最小例子。",
                "围绕最核心的 2-3 个概念做主动回忆，能用自己的话解释清楚。",
                "把新旧知识连起来，用对比、类比和反例建立结构。",
                "做接近真实场景的练习，记录错误类型并针对性补缺。",
                "完成一个小作品或讲解，接受反馈，形成个人复盘手册。"
        };

        List<Milestone> milestones = new ArrayList<Milestone>();
        for (int i = 0; i < weeks; i++) {
            int phase = weeks == 1 ? 4 : (int) Math.round(i * 4.0 / (weeks - 1));
            List<String> outcomes;
            switch (phase) {
                case 0:
                    outcomes = Arrays.asList(
                            "能用 3 句话说明「" + goal + "」要解决的问题",
                            "列出 8-12 个核心术语，并标注已知/未知",
                            "完成并运行一个最小示例");
                    break;
                case 1:
                    outcomes = Arrays.asList(
                            "不看资料，用自己的话解释 3 个核心概念",
                            "能指出两个相邻概念的区别",
                            "整理一页错题或卡点清单");
                    break;
                case 2:
                    outcomes = Arrays.asList(
                            "用类比和反例各解释一次核心概念",
                            "画出概念之间的关系图",
                            "能判断一个场景是否适用所学方法");
                    break;
                case 3:
                    outcomes = Arrays.asList(
                            "独立完成 2 个递进练习",
                            "把错误归因为「概念 / 步骤 / 表达」三类",
                            "针对最高频错误做一次专项复习");
                    break;
                default:
                    outcomes = Arrays.asList(
                            "产出一个可展示的小作品或 5 分钟讲解",
                            "用费曼法向非专业朋友讲清核心逻辑",
                            "写一页「下一步怎么继续学」的行动清单");
                    break;
            }

            List<String> practice;
            switch (phase) {
                case 0:
                    practice = Arrays.asList(
                            "用 25 分钟浏览全局目录，写下已知与未知",
                            "跟着一个最小例子动手做一遍，不追求完美");
                    break;
                case 1:
                    practice = Arrays.asList(
                            "每天 15 分钟无提示回忆，再对照资料补缺",
                            "把 3 个概念各造一个自己的例子");
                    break;
                case 2:
                    practice = Arrays.asList(
                            "做一张对比表：相似概念、差异、适用场景",
                            "找一个反例，解释它为什么绕过了所学规则");
                    break;
                case 3:
                    practice = Arrays.asList(
                            "限时完成一组练习，再逐题复盘",
                            "把错题重做一遍，间隔一天后再测");
                    break;
                default:
                    practice = Arrays.asList(
                            "用一个下午完成小作品，并记录取舍理由",
                            "向朋友讲解 5 分钟，收集两个追问");
                    break;
            }
            milestones.add(new Milestone(
                    i + 1,
                    "第 " + (i + 1) + " 周 · " + names[phase],
                    focuses[phase],
                    outcomes,
                    practice
            ));
        }

        String overview = String.format(
                "用 %d 周、每周 %d 小时，从「%s」出发，把「%s」拆成可练习、可验收的小步。",
                weeks, weeklyHours, PromptLibrary.levelLabel(level), goal);

        List<String> tips = Arrays.asList(
                "每天先做 15 分钟主动回忆，再看资料；输入时间不要超过练习时间。",
                "每周留出一次 20 分钟的「无新内容」复盘，只整理错题和卡点。",
                "学完一个概念，立刻用它解释一个新例子；讲不清就是还没掌握。",
                "把手机放到另一个房间，用 25 分钟专注块推进，比连续低效学习更有效。"
        );

        return new StudyPlan(
                UUID.randomUUID().toString(),
                goal,
                level,
                weeklyHours,
                weeks,
                overview,
                milestones,
                tips,
                "demo",
                System.currentTimeMillis()
        );
    }

    public static List<QuizQuestion> quiz(String topic, String difficulty, int count) {
        List<QuizQuestion> bank = bankFor(topic);
        return bank.subList(0, Math.min(count, bank.size()));
    }

    private static List<QuizQuestion> bankFor(String topic) {
        String key = topic == null ? "" : topic.toLowerCase(Locale.ROOT);
        if (containsAny(key, "java", "jvm", "集合", "泛型", "并发")) {
            return javaBank();
        }
        if (containsAny(key, "spring", "springboot", "spring boot", "ioc", "aop")) {
            return springBank();
        }
        if (containsAny(key, "算法", "数据结构", "leetcode", "复杂度", "二叉树", "图")) {
            return algorithmBank();
        }
        if (containsAny(key, "机器学习", "深度学习", "ai", "神经网络", "模型", "llm", "大模型")) {
            return machineLearningBank();
        }
        if (containsAny(key, "数学", "线代", "线性代数", "概率", "微积分", "高数", "统计")) {
            return mathBank();
        }
        if (containsAny(key, "英语", "english", "单词", "口语", "雅思", "托福")) {
            return englishBank();
        }
        return generalLearningBank();
    }

    private static List<QuizQuestion> javaBank() {
        return Arrays.asList(
                q("在 Java 中，ArrayList 按下标随机访问元素的时间复杂度通常是？",
                        Arrays.asList("O(1)", "O(log n)", "O(n)", "O(n log n)"), 0,
                        "ArrayList 底层是连续数组，已知下标时可以直接定位，因此平均为 O(1)。插入/删除中间元素才需要移动数据。"),
                q("比较两个 String 的内容是否相同，应该优先使用哪个方法？",
                        Arrays.asList("==", "equals()", "hashCode()", "toString()"), 1,
                        "== 比较引用是否指向同一对象；equals() 比较字符串内容。hashCode() 只能说明哈希是否相同，不能保证内容相同。"),
                q("Java 接口中的 default 方法主要解决了什么问题？",
                        Arrays.asList("允许接口拥有实例字段", "让接口支持多重继承状态", "在不破坏已有实现类的前提下新增方法", "让所有方法自动变成静态方法"), 2,
                        "default 方法让接口可以新增带默认实现的方法，已有实现类不必被迫修改；它并不会让接口持有实例状态。"),
                q("HashMap 在哈希分布均匀、容量合理时，get 操作的平均时间复杂度是？",
                        Arrays.asList("O(1)", "O(log n)", "O(n)", "O(n²)"), 0,
                        "理想情况下通过哈希直接定位桶，平均 O(1)。极端哈希冲突时可能退化为链表，Java 8 起长链表会树化。"),
                q("Java 中的受检异常（checked exception）要求调用方做什么？",
                        Arrays.asList("必须捕获或声明抛出", "必须记录日志", "必须转换成运行时异常", "可以完全忽略"), 0,
                        "受检异常在编译期被检查，调用方必须用 try/catch 处理，或在方法签名上声明 throws。"),
                q("try-with-resources 能自动关闭资源，是因为资源对象实现了哪个接口？",
                        Arrays.asList("Runnable", "AutoCloseable", "Serializable", "Cloneable"), 1,
                        "try-with-resources 会调用资源的 close()。只要实现 AutoCloseable（或它的子接口 Closeable）即可。")
        );
    }

    private static List<QuizQuestion> springBank() {
        return Arrays.asList(
                q("Spring 的 IoC 容器最核心的职责是什么？",
                        Arrays.asList("自动生成数据库表", "管理对象的创建、装配与生命周期", "替代所有业务逻辑", "负责前端路由"), 1,
                        "IoC（控制反转）把对象创建和依赖装配交给容器，降低组件之间的耦合。"),
                q("同一个类中，一个方法直接调用本类的 @Transactional 方法，事务通常为什么可能不生效？",
                        Arrays.asList("Spring 不支持事务", "调用没有经过代理对象", "数据库不支持事务", "方法必须是 static"), 1,
                        "Spring 事务通常基于代理。类内自调用走的是 this，不经过代理，因此切面不会生效。"),
                q("Spring 单例 Bean 默认是线程安全的吗？",
                        Arrays.asList("是，容器会自动加锁", "否，需要开发者自己保证无共享可变状态", "只在 Web 请求中安全", "取决于 JDK 版本"), 1,
                        "单例只保证一个实例，不保证线程安全。无状态 Bean 天然安全；有可变成员变量时需要额外同步或改为原型/局部变量。"),
                q("构造器注入相比字段注入的主要优势是？",
                        Arrays.asList("可以绕过循环依赖", "依赖显式、对象创建后即完整，便于测试", "启动速度更快", "不需要写 import"), 1,
                        "构造器注入让依赖在对象创建时就必须齐全，字段可设为 final，也更容易在单元测试中直接 new。"),
                q("@RestController 与 @Controller 的关键区别是？",
                        Arrays.asList("@RestController 只能返回 HTML", "@RestController 默认将返回值写入响应体", "@Controller 不能处理 JSON", "两者完全等价"), 1,
                        "@RestController = @Controller + @ResponseBody，默认把返回值序列化到响应体，适合 REST API。"),
                q("Spring Boot Actuator 的主要用途是？",
                        Arrays.asList("生成前端页面", "提供健康检查、指标等生产级端点", "替代 Maven", "管理 Git 分支"), 1,
                        "Actuator 暴露 health、metrics、info 等端点，便于监控与运维；生产环境应控制暴露范围。")
        );
    }

    private static List<QuizQuestion> algorithmBank() {
        return Arrays.asList(
                q("对有序数组做二分查找，时间复杂度是？",
                        Arrays.asList("O(1)", "O(log n)", "O(n)", "O(n log n)"), 1,
                        "每次把搜索区间缩小一半，最多 log₂n 次比较。前提是数据有序且支持随机访问。"),
                q("栈（Stack）的核心访问规则是？",
                        Arrays.asList("先进先出", "后进先出", "随机访问", "按优先级出队"), 1,
                        "栈是 LIFO（后进先出）；队列才是 FIFO。递归调用栈、括号匹配都是典型应用。"),
                q("在无权图中求两点间最短路径，通常优先使用？",
                        Arrays.asList("深度优先搜索", "广度优先搜索", "快速排序", "并查集"), 1,
                        "无权图每条边代价相同，BFS 按层扩展，第一次到达目标时就是最短路径。"),
                q("快速排序在最坏情况下的时间复杂度是？",
                        Arrays.asList("O(log n)", "O(n)", "O(n log n)", "O(n²)"), 3,
                        "当每次划分极不均衡（例如已排序数组选首元素为基准）时会退化到 O(n²)。随机化基准可降低概率。"),
                q("哈希表解决冲突的常见方法不包括？",
                        Arrays.asList("链地址法", "开放寻址法", "再哈希法", "二分查找法"), 3,
                        "二分查找要求有序结构，不是哈希冲突处理策略。链地址法和开放寻址法最常见。"),
                q("动态规划相比朴素递归的关键改进通常是？",
                        Arrays.asList("减少代码行数", "缓存重叠子问题的结果", "避免使用数组", "保证结果一定唯一"), 1,
                        "动态规划通过记忆化或自底向上填表，避免重复计算重叠子问题，把指数级搜索降为多项式级。")
        );
    }

    private static List<QuizQuestion> machineLearningBank() {
        return Arrays.asList(
                q("模型在训练集上表现很好、在测试集上明显变差，最可能是？",
                        Arrays.asList("欠拟合", "过拟合", "数据泄漏", "学习率过低"), 1,
                        "这是过拟合的典型信号：模型记住了训练集噪声，泛化能力不足。可用正则化、早停、更多数据缓解。"),
                q("验证集（validation set）的主要作用是？",
                        Arrays.asList("最终评估模型", "调参与选择模型", "训练模型参数", "扩充训练数据"), 1,
                        "验证集用于调超参数和模型选择；测试集应只在最后使用，避免信息泄漏。"),
                q("Precision（精确率）的定义是？",
                        Arrays.asList("TP / (TP + FN)", "TP / (TP + FP)", "(TP + TN) / 总数", "TN / (TN + FP)"), 1,
                        "精确率衡量「预测为正的样本中有多少是真的正」。TP/(TP+FN) 是召回率。"),
                q("L2 正则化的主要效果是？",
                        Arrays.asList("让参数倾向于变小", "增加模型参数量", "删除所有特征", "提高训练集准确率到 100%"), 0,
                        "L2 在损失中加入参数平方和，抑制过大权重，降低过拟合风险。"),
                q("类别极不平衡时，只看准确率的主要问题是？",
                        Arrays.asList("计算太慢", "多数类会掩盖少数类的表现", "模型无法训练", "准确率一定为 0"), 1,
                        "例如 99% 负样本时，全预测为负也能得到 99% 准确率。应结合 precision、recall、F1、AUC 等指标。"),
                q("K 折交叉验证的主要目的是？",
                        Arrays.asList("增加训练数据量", "更稳健地估计泛化性能", "替代特征工程", "保证模型一定更准"), 1,
                        "把数据分成 K 份轮流验证，能减少单次划分带来的偶然性，更稳健地估计模型表现。")
        );
    }

    private static List<QuizQuestion> mathBank() {
        return Arrays.asList(
                q("函数 f(x)=x² 的导数是？",
                        Arrays.asList("x", "2x", "x²/2", "2"), 1,
                        "幂函数求导法则：(xⁿ)' = n·xⁿ⁻¹，所以 (x²)' = 2x。"),
                q("矩阵 A 的特征值 λ 满足哪个等式？",
                        Arrays.asList("Av = λv（v 为非零向量）", "A + v = λ", "Av = 0", "Aλ = v"), 0,
                        "特征向量 v 在变换 A 下只被缩放 λ 倍：Av = λv，且 v 非零。"),
                q("若事件 A、B 相互独立，则 P(A∩B) 等于？",
                        Arrays.asList("P(A) + P(B)", "P(A) × P(B)", "P(A) − P(B)", "P(A) / P(B)"), 1,
                        "独立意味着一个事件发生不改变另一个事件的概率，因此联合概率等于边缘概率之积。"),
                q("矩阵乘法 AB 有意义的前提是？",
                        Arrays.asList("A 和 B 行数相同", "A 的列数等于 B 的行数", "A 和 B 都是方阵", "A 的秩等于 B 的秩"), 1,
                        "若 A 是 m×n、B 是 p×q，则必须 n=p，结果才是 m×q 矩阵。"),
                q("定积分 ∫₀¹ 2x dx 的值是？",
                        Arrays.asList("0", "1", "2", "1/2"), 1,
                        "原函数是 x²，代入上下限：1² − 0² = 1。"),
                q("贝叶斯公式主要用来计算？",
                        Arrays.asList("后验概率", "导数", "矩阵秩", "积分面积"), 0,
                        "贝叶斯公式 P(A|B)=P(B|A)P(A)/P(B) 用先验和似然更新出后验概率。")
        );
    }

    private static List<QuizQuestion> englishBank() {
        return Arrays.asList(
                q("间隔重复（spaced repetition）为什么有效？",
                        Arrays.asList("让学习时间更长", "在遗忘临界点复习，强化长期记忆", "避免所有输出练习", "只适合背单词"), 1,
                        "间隔重复利用遗忘曲线，在即将遗忘时复习，用更少总时间获得更牢固的长期记忆。"),
                q("可理解输入（comprehensible input）大致强调？",
                        Arrays.asList("只学语法规则", "接触略高于当前水平的真实语言材料", "完全依赖翻译", "只做选择题"), 1,
                        "输入应大部分可理解、少量有挑战，让学习者从语境中吸收语言，而不是只背规则。"),
                q("英语中的 collocation 指的是？",
                        Arrays.asList("单词的固定搭配", "音标", "从句类型", "时态变化"), 0,
                        "搭配是母语者习惯一起使用的词，如 make a decision（而不是 do a decision）。"),
                q("shadowing（影子跟读）主要训练什么？",
                        Arrays.asList("拼写", "语音、节奏与流利度", "语法分析", "阅读理解"), 1,
                        "跟读母语者的音频，模仿语音、重音、语调与节奏，能提升口语流利度和听力辨音。"),
                q("主动回忆（active recall）与反复阅读相比，优势是？",
                        Arrays.asList("更省力", "更能暴露记忆缺口并强化提取路径", "不需要反馈", "只适合短期记忆"), 1,
                        "尝试从记忆中提取会暴露卡点，并强化未来提取的路径；反复阅读容易产生「熟悉感」的错觉。"),
                q("提高口语输出质量，最有效的反馈循环通常是？",
                        Arrays.asList("只看不练", "输出 → 获得针对性反馈 → 修正后再次输出", "只背单词", "只做听力"), 1,
                        "输出暴露问题，反馈指出可改进点，再次输出把修正变成能力。缺少任何一环都容易停滞。")
        );
    }

    private static List<QuizQuestion> generalLearningBank() {
        return Arrays.asList(
                q("主动回忆（active recall）指的是？",
                        Arrays.asList("反复阅读材料", "合上资料，尝试从记忆中提取", "抄写笔记", "看视频"), 1,
                        "主动回忆要求大脑主动提取信息，比被动重读更能暴露缺口、巩固记忆。"),
                q("间隔重复的最佳时机通常是？",
                        Arrays.asList("刚学完立刻重复十次", "在即将遗忘时复习", "只在考试前复习", "每天固定同一时间读一遍"), 1,
                        "在遗忘临界点复习，用较少次数获得更长的记忆保持。间隔应随掌握程度逐步拉长。"),
                q("交错练习（interleaving）的核心做法是？",
                        Arrays.asList("一次只练一个题型直到熟练", "混合练习不同类型的问题", "只看答案", "延长学习时间"), 1,
                        "交错练习迫使大脑辨别题型与选择策略，虽然当下更吃力，但迁移表现通常更好。"),
                q("费曼技巧最关键的一步是？",
                        Arrays.asList("抄写定义", "用简单语言向小白解释并找出卡壳处", "背更多术语", "做更多选择题"), 1,
                        "讲不清的地方就是理解缺口。用简单语言解释、暴露缺口、再回去补，是费曼技巧的核心循环。"),
                q("测验效应（testing effect）说明？",
                        Arrays.asList("考试只用于评分", "提取练习本身能促进学习", "测验越多越焦虑", "选择题比开放题好"), 1,
                        "测验不只是评估，更是一种学习事件。主动提取会强化记忆，即使答错也有助于后续学习。"),
                q("刻意练习（deliberate practice）最强调？",
                        Arrays.asList("重复已经熟练的动作", "针对薄弱环节设定明确目标并获得反馈", "长时间无目标练习", "只看高手表演"), 1,
                        "刻意练习发生在舒适区边缘：明确目标、专注练习、即时反馈、不断修正。")
        );
    }

    private static QuizQuestion q(String question, List<String> options, int answerIndex, String explanation) {
        return new QuizQuestion(question, options, answerIndex, explanation);
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static String topic(String message) {
        if (message == null || message.trim().isEmpty()) {
            return "这个主题";
        }
        String cleaned = message.replaceAll("\\s+", " ").trim();
        int cut = cleaned.length();
        String[] marks = {"？", "?", "。", "！", "!", "，", ","};
        for (String mark : marks) {
            int index = cleaned.indexOf(mark);
            if (index > 0 && index < cut) {
                cut = index;
            }
        }
        cleaned = cleaned.substring(0, cut).trim();
        if (cleaned.length() > 32) {
            cleaned = cleaned.substring(0, 32) + "…";
        }
        return cleaned.trim().isEmpty() ? "这个主题" : cleaned;
    }
}
