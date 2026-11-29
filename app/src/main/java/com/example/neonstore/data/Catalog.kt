package com.example.neonstore.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tablet
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Category(val title: String, val icon: ImageVector)

data class Product(
    val id: Int,
    val name: String,
    val brand: String,
    val category: String,
    val price: Int,
    val oldPrice: Int? = null,
    val rating: Float,
    val reviews: Int,
    val icon: ImageVector,
    val gradient: List<Color>,
    val variants: List<Color>,
    val tag: String? = null,
    val description: String,
    val specs: List<Pair<String, String>>,
) {
    val discountPercent: Int?
        get() = oldPrice?.let { ((it - price) * 100f / it).toInt() }
}

data class Promo(
    val title: String,
    val subtitle: String,
    val cta: String,
    val icon: ImageVector,
    val gradient: List<Color>,
)

object Catalog {

    const val ALL = "Усі"

    val categories = listOf(
        Category(ALL, Icons.Rounded.Apps),
        Category("Аудіо", Icons.Rounded.Headphones),
        Category("Смартфони", Icons.Rounded.Smartphone),
        Category("Годинники", Icons.Rounded.Watch),
        Category("Ігри", Icons.Rounded.SportsEsports),
        Category("Ноутбуки", Icons.Rounded.Laptop),
        Category("Камери", Icons.Rounded.PhotoCamera),
    )

    private val pinkViolet = listOf(Color(0xFFFF4E9A), Color(0xFF8B5CF6))
    private val cyanBlue = listOf(Color(0xFF22D3EE), Color(0xFF3B82F6))
    private val limeTeal = listOf(Color(0xFFA3E635), Color(0xFF14B8A6))
    private val orangePink = listOf(Color(0xFFFB923C), Color(0xFFF43F5E))
    private val violetBlue = listOf(Color(0xFF8B5CF6), Color(0xFF22D3EE))
    private val goldOrange = listOf(Color(0xFFFACC15), Color(0xFFFB923C))

    private val black = Color(0xFF1F2937)
    private val white = Color(0xFFF3F4F6)
    private val pink = Color(0xFFFF4E9A)
    private val cyan = Color(0xFF22D3EE)
    private val lime = Color(0xFFA3E635)
    private val violet = Color(0xFF8B5CF6)

    val promos = listOf(
        Promo("Чорна п'ятниця", "Знижки до −40% на аудіо", "Дивитись", Icons.Rounded.Headphones, pinkViolet),
        Promo("Нові геймпади", "Безкоштовна доставка сьогодні", "Купити", Icons.Rounded.SportsEsports, cyanBlue),
        Promo("Смарт-годинники", "Подарунок до замовлення", "Обрати", Icons.Rounded.Watch, limeTeal),
    )

    val products = listOf(
        Product(
            1, "Pulse Max ANC", "Sonora", "Аудіо", 8999, 11999, 4.9f, 1284,
            Icons.Rounded.Headphones, pinkViolet, listOf(black, white, pink), "−25%",
            "Повнорозмірні навушники з активним шумозаглушенням, просторовим звуком і автономністю до 60 годин. " +
                "Мʼякі амбушури з піною з памʼяттю форми не втомлюють навіть після цілого дня.",
            listOf("Автономність" to "60 год", "Bluetooth" to "5.4", "Вага" to "250 г", "ANC" to "−45 дБ"),
        ),
        Product(
            2, "Nova X Pro", "Orbit", "Смартфони", 32999, null, 4.8f, 932,
            Icons.Rounded.Smartphone, cyanBlue, listOf(black, cyan, violet), "Новинка",
            "Флагман з екраном 6.7\" 144 Гц, потрійною камерою 200 Мп і швидкою зарядкою на 120 Вт. " +
                "Корпус з титану й скла Gorilla Glass Victus 3.",
            listOf("Екран" to "6.7\" 144 Гц", "Камера" to "200 Мп", "Памʼять" to "512 ГБ", "Зарядка" to "120 Вт"),
        ),
        Product(
            3, "Orbit Watch 3", "Orbit", "Годинники", 12499, 13999, 4.7f, 611,
            Icons.Rounded.Watch, limeTeal, listOf(black, lime, white), "Хіт",
            "Смарт-годинник з AMOLED-екраном, ЕКГ, вимірюванням кисню в крові та GPS. " +
                "Понад 100 спортивних режимів і захист від води до 50 метрів.",
            listOf("Екран" to "1.9\" AMOLED", "Автономність" to "14 днів", "Захист" to "5 ATM", "GPS" to "Двочастотний"),
        ),
        Product(
            4, "Vortex Pad", "Kinetic", "Ігри", 2899, 3499, 4.6f, 2210,
            Icons.Rounded.SportsEsports, orangePink, listOf(black, white, pink), "−17%",
            "Бездротовий геймпад з датчиками Холла, тактильним відгуком і RGB-підсвіткою. " +
                "Працює з ПК, смартфонами та консолями.",
            listOf("Звʼязок" to "2.4 ГГц / BT", "Автономність" to "40 год", "Стіки" to "Hall Effect", "Вага" to "230 г"),
        ),
        Product(
            5, "Aero Book 14", "Lumen", "Ноутбуки", 54999, null, 4.9f, 402,
            Icons.Rounded.LaptopMac, violetBlue, listOf(white, black), "Топ",
            "Ультратонкий ноутбук вагою 1.1 кг з OLED-екраном 2.8K і процесором нового покоління. " +
                "Ідеальний для навчання, дизайну та подорожей.",
            listOf("Екран" to "14\" OLED 2.8K", "RAM" to "32 ГБ", "SSD" to "1 ТБ", "Вага" to "1.1 кг"),
        ),
        Product(
            6, "Snap Mini 4K", "Optix", "Камери", 18499, 21999, 4.5f, 288,
            Icons.Rounded.PhotoCamera, goldOrange, listOf(black, white), "−16%",
            "Компактна бездзеркальна камера з 4K-відео 60 fps, стабілізацією та поворотним екраном. " +
                "Ідеальна для влогів і подорожей.",
            listOf("Матриця" to "26 Мп", "Відео" to "4K 60 fps", "Стабілізація" to "5 осей", "Вага" to "390 г"),
        ),
        Product(
            7, "Bass Cube", "Sonora", "Аудіо", 3799, null, 4.7f, 1530,
            Icons.Rounded.Speaker, cyanBlue, listOf(black, cyan, pink),
            description = "Портативна колонка з потужним басом, захистом IP67 і підсвіткою, що реагує на музику. " +
                "Зʼєднай дві колонки — отримай стерео.",
            specs = listOf("Потужність" to "40 Вт", "Захист" to "IP67", "Автономність" to "24 год", "Вага" to "680 г"),
        ),
        Product(
            8, "Echo Buds", "Sonora", "Аудіо", 4299, 4999, 4.6f, 3120,
            Icons.Rounded.Headset, limeTeal, listOf(white, black, lime), "−14%",
            "Бездротові навушники-вкладиші з шумозаглушенням і прозорим режимом. " +
                "Кейс з бездротовою зарядкою дає ще 30 годин музики.",
            listOf("Автономність" to "8 + 30 год", "ANC" to "Так", "Захист" to "IPX5", "Bluetooth" to "5.3"),
        ),
        Product(
            9, "Flex Tab 11", "Orbit", "Смартфони", 19999, null, 4.4f, 517,
            Icons.Rounded.Tablet, pinkViolet, listOf(black, white, violet),
            description = "Планшет 11\" з екраном 120 Гц, стилусом у комплекті та чотирма динаміками. " +
                "Для нотаток, малювання та серіалів.",
            specs = listOf("Екран" to "11\" 120 Гц", "Памʼять" to "256 ГБ", "Стилус" to "У комплекті", "Батарея" to "10 000 мА·год"),
        ),
        Product(
            10, "Retro Console", "Kinetic", "Ігри", 6499, 7999, 4.8f, 845,
            Icons.Rounded.VideogameAsset, violetBlue, listOf(black, white), "Хіт",
            "Кишенькова консоль з 5.5\" екраном, підтримкою емуляторів і HDMI-виходом. " +
                "Сотні класичних ігор у твоїй кишені.",
            listOf("Екран" to "5.5\" IPS", "Памʼять" to "128 ГБ", "Автономність" to "8 год", "Вихід" to "HDMI"),
        ),
        Product(
            11, "Click Pro Mouse", "Kinetic", "Ноутбуки", 2199, null, 4.7f, 1902,
            Icons.Rounded.Mouse, orangePink, listOf(black, white, pink),
            description = "Легка ігрова миша вагою 58 г із сенсором 26 000 DPI та бездротовим звʼязком без затримок.",
            specs = listOf("Сенсор" to "26 000 DPI", "Вага" to "58 г", "Звʼязок" to "2.4 ГГц", "Автономність" to "90 год"),
        ),
        Product(
            12, "Type 75 Keyboard", "Lumen", "Ноутбуки", 4599, 5299, 4.8f, 744,
            Icons.Rounded.Keyboard, goldOrange, listOf(white, black, cyan), "−13%",
            "Механічна клавіатура 75% з гарячою заміною перемикачів, алюмінієвим корпусом і RGB.",
            listOf("Формат" to "75%", "Перемикачі" to "Hot-swap", "Корпус" to "Алюміній", "Звʼязок" to "BT / USB-C"),
        ),
        Product(
            13, "Vlog Cam", "Optix", "Камери", 9999, null, 4.3f, 190,
            Icons.Rounded.Videocam, cyanBlue, listOf(black, white), "Новинка",
            description = "Екшн-камера з 5.3K відео, стабілізацією HyperSmooth і двома екранами для селфі.",
            specs = listOf("Відео" to "5.3K", "Захист" to "10 м", "Екрани" to "2", "Вага" to "150 г"),
        ),
        Product(
            14, "Mini Phone S", "Orbit", "Смартфони", 15999, 17999, 4.5f, 1050,
            Icons.Rounded.PhoneAndroid, limeTeal, listOf(lime, black, white), "−11%",
            "Компактний смартфон 5.9\" для однієї руки з потужним процесором і чистим Android.",
            listOf("Екран" to "5.9\" OLED", "Камера" to "50 Мп", "Памʼять" to "256 ГБ", "Батарея" to "4500 мА·год"),
        ),
    )
}
