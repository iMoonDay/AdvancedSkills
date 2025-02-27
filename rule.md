参数初始化转换规则
以下是从旧风格（基于 initSettings 的 settings.addParameter）转换为新风格（基于类的成员变量和 param 函数）的详细规则：
1. 参数定义位置
   旧风格: 参数通过 settings.addParameter 在 initSettings 方法中定义。
   新风格: 参数定义移到类的私有属性中，作为类的成员变量，使用 param 函数或其变体构建。
   规则: 将每个 settings.addParameter 调用转换为一个 private val 成员变量。
2. 参数配置的基本转换
   无增幅参数
   旧风格: settings.addParameter(name, baseValue)
   新风格: private val paramName = param(name, baseValue).build()
   说明:
   paramName 是参数的变量名，通常与 name 保持一致（去掉引号并符合命名规范）。
   baseValue 是初始值，直接使用具体数值。
   有增幅参数
   旧风格: settings.addParameter(name, baseValue, enhancementId, value, operation)
   新风格:
   kotlin
   private val paramName = param(name, baseValue)
   .enhance(enhancementId, operation)
   .value(value)
   .build()
   说明:
   enhancementId 是增强标识符。
   operation 是增强操作（如 EnhancementOperation.MULTIPLY_TOTAL）。
   value 是增强值。
3. 数字类型参数的处理
   规则: 根据 baseValue 的类型自动推断 param 的泛型类型。
   示例:
   如果 baseValue = 10（整数），则使用 param(name, 10)。
   如果 baseValue = 1.5（双精度浮点数），则使用 param(name, 1.5)。
   如果 baseValue = 2.0f（单精度浮点数），则使用 param(name, 2.0f)。
   注意: 不需要显式指定泛型，已经处理所有相关类型的重载。
4. 特殊参数类型的处理
   规则: 根据参数的名称或用途，选择合适的 param 变体。
   变体列表:
   充电时间: paramChargeTime(name, value)
   移动惩罚: paramMovementPenalty(name, value)
   其他特殊类型: 根据上下文手动判断，默认为 param(name, value)。
   示例:
   旧风格: settings.addParameter("charge_time", 2.0)
   新风格: private val chargeTime = paramChargeTime("charge_time", 2.0).build()
5. 最大值和最小值的配置
   适用场景: 所有数字类型的参数获取函数（如 getIntParam、getDoubleParam、getFloatParam等）都可能指定 min 和 max。
   规则: 从参数获取函数中提取 min 和 max，添加到 param 的链式调用中。
   配置方式:
   两者都指定: .range(min, max)
   仅指定 min: .min(min)
   仅指定 max: .max(max)
   未指定: 不添加任何配置。
   位置: 在 param() 之后、.enhance()（如果有）之前调用。
   示例:
   旧风格: getDoubleParam("speed", player, 1.0, 0.0, 2.0)
   新风格:
   kotlin
   private val speed = param("speed", 1.0)
   .range(0.0, 2.0)
   .build()
6. 增幅部分的处理
   旧风格: 在 addParameter 中通过 enhancementId、value 和 operation 指定。
   新风格: 使用 .enhance() 和 .value() 配置。
   规则:
   enhancementId: 在 .enhance(enhancementId, operation) 中指定。
   operation: 在 .enhance(enhancementId, operation) 中指定。
   value: 在 .value(value) 中指定。
   示例:
   旧风格: settings.addParameter("damage", 1.0, "boost", 0.2, EnhancementOperation.ADD)
   新风格:
   kotlin
   private val damage = param("damage", 1.0)
   .enhance("boost", EnhancementOperation.ADD)
   .value(0.2)
   .build()
7. 其他配置项的处理
   最大等级 (maxLevel)
   旧风格: 在 addParameter 中通过 maxLevel 指定。
   新风格:
   如果 maxLevel = 5（默认值），不调用 .maxLevel(5)。
   如果 maxLevel ≠ 5，添加 .maxLevel(maxLevel)。
   示例:
   旧风格: settings.addParameter("power", 1.0, maxLevel = 3)
   新风格:
   kotlin
   private val power = param("power", 1.0)
   .maxLevel(3)
   .build()
   描述参数 (descArg)
   旧风格: 在 addParameter 中通过 descArg 指定。
   新风格: 在链式调用中添加 .descArg(type)。
   示例:
   旧风格: settings.addParameter("damage", 1.0, descArg = ArgFormatter.INT_PERCENT)
   新风格:
   kotlin
   private val damage = param("damage", 1.0)
   .descArg(ArgFormatter.INT_PERCENT)
   .build()
8. 字段引用的修改
   旧风格: 使用常量或变量引用（如 DEFAULT_SPEED_BOOST）。
   新风格: 直接使用具体数值。
   规则: 将常量替换为具体值（如 DEFAULT_SPEED_BOOST = 0.2 替换为 0.2）。
   示例:
   旧风格: settings.addParameter("speed", DEFAULT_SPEED_BOOST)
   新风格: private val speed = param("speed", 0.2).build()
9. 参数获取方式
   旧风格: 使用 getDoubleParam、getIntParam 等函数。
   新风格: 使用 param.get(player) 或 param.get()。
   规则:
   如果获取函数需要 player 参数（如 getDoubleParam(name, player, ...)），使用 param.get(player)。
   如果没有 player 参数，使用 param.get()。
   示例:
   旧风格: val value = getDoubleParam("damage", player, 1.0, 0.0, 2.0)
   新风格: val value = damage.get(player)
   完整转换示例
   旧风格代码
   kotlin
   override fun initSettings(settings: SkillSettings) {
   settings.addParameter(
   name = "damage_boost",
   baseValue = DEFAULT_DAMAGE_BOOST,  // 假设 DEFAULT_DAMAGE_BOOST = 1.0
   enhancementId = "damage",
   value = 0.2,
   operation = EnhancementOperation.MULTIPLY_TOTAL,
   descArg = ArgFormatter.INT_PERCENT,
   maxLevel = 4
   )
   }

   val damageBoost = getDoubleParam("damage_boost", player, DEFAULT_DAMAGE_BOOST, 0.0, 2.0)
   新风格代码
   kotlin
   private val damageBoost = param("damage_boost", 1.0)
   .range(0.0, 2.0)  // min = 0.0, max = 2.0
   .enhance("damage", EnhancementOperation.MULTIPLY_TOTAL)
   .value(0.2)
   .descArg(ArgFormatter.INT_PERCENT)
   .maxLevel(4)  // maxLevel ≠ 5
   .build()
   
   val damageBoostValue = damageBoost.get(player)
10. 如果原先的音效事件调用了playSoundFromParam函数，替换成param.playSoundFromEntity(null, player)
注意事项
类型推断: 根据 baseValue 的值自动推断参数类型（如 1 为 Int，1.0 为 Double）。
特殊变体: 检查参数名（如 charge_time、movement_penalty）以选择 paramChargeTime 或 paramMovementPenalty。
Min/Max: 对所有数字类型（Int、Double、Float）均适用，确保从获取函数中提取。
默认值: 尽量使用具体数值，且保留原值，例如20 * 30不要改成600，避免引用常量。
代码位置: 将参数定义放在类级别，获取逻辑放在使用处。
