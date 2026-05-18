package com.myproject.optika.auth.config;

import com.myproject.optika.auth.entity.Role;
import com.myproject.optika.auth.entity.RoleName;
import com.myproject.optika.auth.entity.User;
import com.myproject.optika.auth.repository.RoleRepository;
import com.myproject.optika.auth.repository.UserRepository;
import com.myproject.optika.catalog.dto.ProductCreateRequest;
import com.myproject.optika.catalog.entity.Brand;
import com.myproject.optika.catalog.entity.Category;
import com.myproject.optika.catalog.repository.BrandRepository;
import com.myproject.optika.catalog.repository.CategoryRepository;
import com.myproject.optika.catalog.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductService productService;

    @Value("${app.admin.email:admin@optika.ru}")
    private String adminEmail;

    @Value("${app.admin.password:Admin123!}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedAdmin();
        seedCatalog();
    }

    private void seedAdmin() {
        if (userRepository.existsByEmail(adminEmail)) return;

        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN not found"));

        User admin = new User();
        admin.setEmail(adminEmail);
        admin.setFirstName("Муслим");
        admin.setLastName("Администратор");
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.getRoles().add(adminRole);
        userRepository.save(admin);

        log.info("==============================================");
        log.info("  Администратор: {}  /  {}", adminEmail, adminPassword);
        log.info("==============================================");
    }

    private void seedCatalog() {
        if (categoryRepository.count() > 0) return;

        // ─── Категории ────────────────────────────────────────────
        Category lenses    = cat("Контактные линзы",      "kontaktnye-linzy",        null, 1);
        Category sunglasses= cat("Солнцезащитные очки",   "solntsezashchitnye-ochki",null, 2);
        Category frames    = cat("Оправы",                 "opravy",                  null, 3);
        Category computer  = cat("Очки для компьютера",   "kompyuternye-ochki",       null, 4);
        Category accessories=cat("Аксессуары",             "aksessuary",              null, 5);

        cat("Однодневные",      "linzy-odnodnevnye",   lenses, 1);
        cat("Двухнедельные",    "linzy-dvuhned",        lenses, 2);
        cat("Месячные",         "linzy-mesyachnye",     lenses, 3);
        cat("Цветные",          "linzy-cvetnye",        lenses, 4);
        cat("Мужские оправы",   "opravy-muzhskie",      frames, 1);
        cat("Женские оправы",   "opravy-zhenskie",      frames, 2);
        cat("Детские оправы",   "opravy-detskie",       frames, 3);
        cat("Растворы",         "rastvory",             accessories, 1);
        cat("Чехлы и футляры",  "chehly",               accessories, 2);

        // ─── Бренды ────────────────────────────────────────────────
        Brand jnj    = brand("Johnson & Johnson", "johnson-johnson");
        Brand alcon  = brand("Alcon",             "alcon");
        Brand cooper = brand("CooperVision",      "coopervision");
        Brand rayban = brand("Ray-Ban",           "ray-ban");
        Brand polar  = brand("Polaroid",          "polaroid");
        Brand armani = brand("Emporio Armani",    "emporio-armani");
        Brand tommy  = brand("Tommy Hilfiger",    "tommy-hilfiger");
        Brand uvex   = brand("UVEX",              "uvex");

        // ─── Товары ────────────────────────────────────────────────
        createProduct("ACUVUE OASYS 1-Day (30 линз)", "acuvue-oasys-1-day",
                "Однодневные силикон-гидрогелевые линзы с технологией HydraLuxe. Обеспечивают комфорт в течение всего дня.",
                jnj, lenses, "2490.00", "1990.00", "AO1D-30", "hit", 120,
                List.of("https://images.unsplash.com/photo-1494869042583-f6c911f04b4c?w=600&h=600&fit=crop"),
                Map.of("Тип", "Однодневные", "Материал", "Силикон-гидрогель", "Водосодержание", "38%"));

        createProduct("Dailies Total 1 (30 линз)", "dailies-total-1",
                "Водоградиентные линзы с уникальной технологией SmarTears. Максимальный комфорт при длительном ношении.",
                alcon, lenses, "2890.00", null, "DT1-30", "hit", 85,
                List.of("https://images.unsplash.com/photo-1578903279423-9fe363f1f7b1?w=600&h=600&fit=crop"),
                Map.of("Тип", "Однодневные", "Материал", "Силикон-гидрогель", "Водосодержание", "80%"));

        createProduct("Biofinity (6 линз)", "biofinity-6",
                "Месячные линзы из запатентованного материала Comfilcon A. Отличная передача кислорода.",
                cooper, lenses, "1890.00", "1490.00", "BIO-6", "sale", 200,
                List.of("https://images.unsplash.com/photo-1530707114297-4af4b3cafe16?w=600&h=600&fit=crop"),
                Map.of("Тип", "Месячные", "Материал", "Comfilcon A", "Водосодержание", "48%"));

        createProduct("Раствор Opti-Free PureMoist 360 мл", "optifree-puremoist-360",
                "Многофункциональный раствор для ухода за контактными линзами. Подходит для всех типов мягких линз.",
                alcon, accessories, "890.00", null, "OF-360", "hit", 300,
                List.of("https://images.unsplash.com/photo-1599243315159-faa0eac09ec1?w=600&h=600&fit=crop"),
                Map.of("Объём", "360 мл", "Тип", "Многофункциональный"));

        createProduct("Air Optix Plus HydraGlyde (6 линз)", "air-optix-hydraglyde",
                "Месячные линзы с двойной защитой от отложений и увлажняющей технологией HydraGlyde.",
                alcon, lenses, "1690.00", null, "AOH-6", null, 150,
                List.of("https://images.unsplash.com/photo-1583947581924-860bda6a26df?w=600&h=600&fit=crop"),
                Map.of("Тип", "Месячные", "Материал", "Лотрафилкон Б", "Водосодержание", "33%"));

        createProduct("ACUVUE OASYS (6 линз)", "acuvue-oasys-6",
                "Двухнедельные линзы с технологиями HYDRACLEAR Plus и UV-блокатором. Для активного образа жизни.",
                jnj, lenses, "1590.00", "1290.00", "AO2W-6", "sale", 180,
                List.of("https://images.unsplash.com/photo-1494869042583-f6c911f04b4c?w=600&h=600&fit=crop"),
                Map.of("Тип", "Двухнедельные", "Материал", "Силикон-гидрогель", "UV-защита", "Да"));

        createProduct("Ray-Ban Aviator Classic RB3025", "ray-ban-rb3025",
                "Легендарные авиаторы — культовая модель с 1937 года. Линзы G-15 с фирменным зелёным оттенком.",
                rayban, sunglasses, "12990.00", null, "RB3025-L0205", "new", 25,
                List.of("https://images.unsplash.com/photo-1572635196237-14b3f281503f?w=600&h=600&fit=crop"),
                Map.of("Форма", "Авиатор", "Материал оправы", "Металл", "Цвет линз", "Зелёный G-15", "UV-защита", "UV400"));

        createProduct("Polaroid PLD 2109/S Polarized", "polaroid-pld-2109",
                "Поляризационные солнцезащитные очки. Устраняют блики от воды и дорожного покрытия.",
                polar, sunglasses, "5490.00", "4490.00", "PLD2109-0JOC3", "new", 40,
                List.of("https://images.unsplash.com/photo-1577803645773-f96470509666?w=600&h=600&fit=crop"),
                Map.of("Форма", "Прямоугольные", "Поляризация", "Да", "UV-защита", "UV400"));

        createProduct("Emporio Armani EA4115 Оправа", "emporio-armani-ea4115",
                "Элегантная прямоугольная оправа из высококачественного ацетата. Дизайн для взыскательных покупателей.",
                armani, frames, "8990.00", null, "EA4115-5017", "new", 15,
                List.of("https://images.unsplash.com/photo-1617791932882-a70117e3564d?w=600&h=600&fit=crop"),
                Map.of("Форма", "Прямоугольная", "Материал", "Ацетат", "Пол", "Унисекс"));

        createProduct("UVEX Компьютерные очки CB1084", "uvex-cb1084",
                "Очки с фильтром синего света для защиты глаз при работе за компьютером. Снижают усталость глаз.",
                uvex, computer, "3290.00", null, "UVEX-CB1084", "new", 60,
                List.of("https://images.unsplash.com/photo-1641048927024-0e801784b4f7?w=600&h=600&fit=crop"),
                Map.of("Фильтр синего света", "Да", "Тип", "Компьютерные", "Материал", "Пластик"));

        createProduct("Tommy Hilfiger TH1652/S", "tommy-hilfiger-th1652",
                "Солнцезащитные очки с фирменным полосатым дизайном Tommy Hilfiger. Сочетание стиля и защиты.",
                tommy, sunglasses, "9490.00", "7990.00", "TH1652-086HA", "new", 20,
                List.of("https://images.unsplash.com/photo-1584036553516-bf83210aa16c?w=600&h=600&fit=crop"),
                Map.of("Форма", "Квадратные", "Материал оправы", "Пластик", "UV-защита", "UV400"));

        log.info("Каталог заполнен: {} категорий, {} брендов, 11 товаров",
                categoryRepository.count(), brandRepository.count());
    }

    /* ── helpers ──────────────────────────────────────────────── */

    private Category cat(String name, String slug, Category parent, int order) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(slug);
        c.setParent(parent);
        c.setSortOrder(order);
        return categoryRepository.save(c);
    }

    private Brand brand(String name, String slug) {
        Brand b = new Brand();
        b.setName(name);
        b.setSlug(slug);
        return brandRepository.save(b);
    }

    private void createProduct(String name, String slug, String description,
                                Brand brand, Category category,
                                String price, String discountPrice, String sku,
                                String badge, int stock,
                                List<String> images, Map<String, String> attrs) {
        if (productService.existsBySlug(slug)) return;
        productService.create(new ProductCreateRequest(
                name, slug, description,
                brand.getId(), category.getId(),
                new BigDecimal(price),
                discountPrice != null ? new BigDecimal(discountPrice) : null,
                sku, badge, images, images.get(0), attrs, stock
        ));
    }
}
