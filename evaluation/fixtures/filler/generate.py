"""Generate the filler modules that grow catalog-java to a real-service size.

The output is deterministic: generate(scale) always returns the same files for the same scale. Modules come
from one fixed, ordered list; a scale takes the first modules that reach its line target, so every rung has
the same mix of module kinds and only the size changes.

Usage: python3 evaluation/fixtures/filler/generate.py --scale 10
"""

import argparse
import hashlib
import json
import sys
from pathlib import Path
from typing import Dict, List, Tuple

BASE_LINES = 1763  # .java lines under catalog-java/src/main before any filler
SCALES = (5, 10, 20)
HERE = Path(__file__).resolve().parent
FIXTURE = HERE.parent / "catalog-java"
MANIFEST = HERE / "catalog-java.json"
SRC = "src/main/java/com/example/catalog"
ROOT_PACKAGE = "com.example.catalog"

# (package, class stem, url segment, human noun)
DOMAINS = (
    ("review", "Review", "reviews", "review"),
    ("wishlist", "Wishlist", "wishlists", "wishlist"),
    ("recommendation", "Recommendation", "recommendations", "recommendation"),
    ("returns", "ReturnRequest", "returns", "return request"),
    ("loyalty", "Loyalty", "loyalty", "loyalty account"),
    ("notification", "Notification", "notifications", "notification"),
    ("audit", "AuditEntry", "audit", "audit entry"),
    ("giftcard", "GiftCard", "gift-cards", "gift card"),
    ("cart", "Cart", "carts", "cart"),
    ("checkout", "Checkout", "checkout", "checkout"),
    ("payment", "Payment", "payments", "payment"),
    ("tax", "TaxRate", "tax", "tax rate"),
    ("search", "SearchQuery", "search", "search query"),
    ("banner", "Banner", "banners", "banner"),
    ("campaign", "Campaign", "campaigns", "campaign"),
    ("membership", "Membership", "memberships", "membership"),
    ("subscription", "Subscription", "subscriptions", "subscription"),
    ("referral", "Referral", "referrals", "referral"),
    ("survey", "Survey", "surveys", "survey"),
    ("support", "SupportTicket", "support", "support ticket"),
    ("faq", "FaqEntry", "faq", "FAQ entry"),
    ("content", "ContentPage", "content", "content page"),
    ("media", "MediaAsset", "media", "media asset"),
    ("seo", "SeoEntry", "seo", "SEO entry"),
    ("procurement", "PurchaseRequest", "procurement", "purchase request"),
    ("partner", "Partner", "partners", "partner"),
    ("affiliate", "Affiliate", "affiliates", "affiliate"),
    ("marketplace", "Listing", "marketplace", "listing"),
    ("storefront", "Storefront", "storefronts", "storefront"),
    ("analytics", "AnalyticsEvent", "analytics", "analytics event"),
    ("experiment", "Experiment", "experiments", "experiment"),
    ("featureflag", "FeatureFlag", "feature-flags", "feature flag"),
    ("localization", "Translation", "translations", "translation"),
    ("currency", "CurrencyRate", "currency-rates", "currency rate"),
    ("fraud", "FraudCheck", "fraud", "fraud check"),
    ("risk", "RiskScore", "risk", "risk score"),
    ("compliance", "ComplianceCase", "compliance", "compliance case"),
    ("consent", "Consent", "consents", "consent"),
    ("address", "AddressBook", "addresses", "address book"),
    ("delivery", "DeliverySlot", "delivery-slots", "delivery slot"),
    ("pickup", "PickupPoint", "pickup-points", "pickup point"),
    ("bundle", "Bundle", "bundles", "bundle"),
    ("giftwrap", "GiftWrap", "gift-wraps", "gift wrap"),
    ("preorder", "Preorder", "preorders", "preorder"),
    ("waitlist", "Waitlist", "waitlists", "waitlist"),
    ("alert", "StockAlert", "alerts", "stock alert"),
    ("compare", "Comparison", "comparisons", "comparison"),
    ("question", "ProductQuestion", "questions", "product question"),
    ("rating", "RatingSummary", "ratings", "rating summary"),
    ("label", "PrintLabel", "labels", "print label"),
)

# (subpackage, class suffix, url segment, human suffix); the first entry is the domain's own root package
FEATURES = (
    ("", "", "", ""),
    ("history", "Event", "history", " event"),
    ("settings", "Setting", "settings", " setting"),
    ("reports", "Report", "reports", " report"),
    ("rules", "Rule", "rules", " rule"),
)

# Optional fields: (java type, field name, column-safe, request default for events)
FIELD_POOL = (
    ("String", "title", '"untitled"'),
    ("String", "note", '""'),
    ("int", "rating", "0"),
    ("long", "points", "0L"),
    ("int", "quantity", "1"),
    ("String", "label", '"default"'),
    ("String", "channel", '"web"'),
    ("int", "priority", "3"),
    ("String", "region", '"KR"'),
    ("String", "reason", '"unspecified"'),
    ("long", "amountCents", "0L"),
    ("Long", "customerId", "null"),
    ("boolean", "active", "true"),
    ("String", "locale", '"ko-KR"'),
    ("String", "reference", '"n/a"'),
    ("int", "attempts", "0"),
    ("String", "source", '"import"'),
    ("long", "weightGrams", "0L"),
)

VARIANTS = ("close", "summary", "recent", "archive")


def _pick(seed: str, n: int, k: int) -> List[int]:
    """k distinct indexes below n, chosen by hashing (stable across Python versions)."""
    order = sorted(range(n), key=lambda i: hashlib.sha256(("%s:%d" % (seed, i)).encode()).hexdigest())
    return sorted(order[:k])


def _num(seed: str, lo: int, hi: int) -> int:
    return lo + int(hashlib.sha256(seed.encode()).hexdigest(), 16) % (hi - lo + 1)


def _snake(camel: str) -> str:
    out = ""
    for i, ch in enumerate(camel):
        if ch.isupper() and i:
            out += "_"
        out += ch.lower()
    return out


def _plural(word: str) -> str:
    if word.endswith("y") and word[-2:-1] not in "aeiou":
        return word[:-1] + "ies"
    if word.endswith(("s", "x", "ch", "sh")):
        return word + "es"
    return word + "s"


def _cap(name: str) -> str:
    return name[0].upper() + name[1:]


def _lower(name: str) -> str:
    return name[0].lower() + name[1:]


class Module:
    def __init__(self, index: int, domain: Tuple[str, str, str, str], feature: Tuple[str, str, str, str]):
        pkg, stem, url, noun = domain
        sub, suffix, url_sub, noun_suffix = feature
        self.index = index
        self.name = stem + suffix
        self.package = ROOT_PACKAGE + "." + pkg + ("." + sub if sub else "")
        self.dir = SRC + "/" + pkg + ("/" + sub if sub else "")
        self.path = "/" + url + ("/" + url_sub if url_sub else "")
        self.noun = noun + noun_suffix
        self.table = _plural(_snake(self.name))
        self.variant = VARIANTS[index % 4]
        self.has_job = index % 3 == 0
        self.has_listener = index % 4 == 1
        self.has_maintenance = index % 3 == 1
        self.reads_item = index % 5 == 2 or index % 7 == 5
        self.reads_price = index % 7 == 5
        self.reads_catalog_table = index % 5 == 4
        self.reads_category = index % 7 == 3
        picked = [FIELD_POOL[i] for i in _pick(self.name, len(FIELD_POOL), 3 + index % 3)]
        if self.reads_item:
            picked.append(("Long", "itemId", "null"))
        self.fields = picked  # besides id, status, createdAt
        self.topic = url.replace("/", "-") + ("-" + url_sub if url_sub else "") + "-events"
        self.cron = "0 %d %d * * *" % (_num(self.name + ":m", 0, 59), _num(self.name + ":h", 0, 5))


def modules() -> List[Module]:
    out = []
    for feature in FEATURES:
        for domain in DOMAINS:
            out.append(Module(len(out), domain, feature))
    return out


# ---------------------------------------------------------------- Java sources


def _entity(m: Module) -> str:
    fields = m.fields
    decls = "".join("    private %s %s;\n\n" % (t, f) for t, f, _ in fields)
    params = ", ".join("%s %s" % (t, f) for t, f, _ in fields)
    assigns = "".join("        this.%s = %s;\n" % (f, f) for _t, f, _ in fields)
    getters = "".join(
        "    public %s %s%s() {\n        return %s;\n    }\n\n" % (t, "is" if t == "boolean" else "get", _cap(f), f)
        for t, f, _ in fields)
    defaults = ", ".join(d if f != "title" and f != "label" and f != "note" else "payload" for _t, f, d in fields)
    return """package {pkg};

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "{table}")
public class {name} {{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

{decls}    protected {name}() {{
    }}

    public {name}({params}) {{
        this.status = "OPEN";
        this.createdAt = Instant.now();
{assigns}    }}

    static {name} fromEvent(String payload) {{
        return new {name}({defaults});
    }}

    public Long getId() {{
        return id;
    }}

    public String getStatus() {{
        return status;
    }}

    public Instant getCreatedAt() {{
        return createdAt;
    }}

{getters}    public boolean isOpen() {{
        return "OPEN".equals(status);
    }}

    public void close() {{
        this.status = "CLOSED";
    }}
}}
""".format(pkg=m.package, table=m.table, name=m.name, decls=decls, params=params, assigns=assigns,
           getters=getters, defaults=defaults)


def _repository(m: Module) -> str:
    return """package {pkg};

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface {name}Repository extends JpaRepository<{name}, Long> {{

    List<{name}> findByStatus(String status);

    long countByStatus(String status);
}}
""".format(pkg=m.package, name=m.name)


def _request(m: Module) -> str:
    comps = ", ".join("%s %s" % (t, f) for t, f, _ in m.fields)
    return "package %s;\n\npublic record %sRequest(%s) {\n}\n" % (m.package, m.name, comps)


def _response(m: Module) -> str:
    comps = ", ".join(["long id", "String status", "Instant createdAt"] + ["%s %s" % (t, f) for t, f, _ in m.fields])
    args = ", ".join(["value.getId()", "value.getStatus()", "value.getCreatedAt()"] + [
        "value.%s%s()" % ("is" if t == "boolean" else "get", _cap(f)) for t, f, _ in m.fields])
    return """package {pkg};

import java.time.Instant;

public record {name}Response({comps}) {{

    static {name}Response from({name} value) {{
        return new {name}Response({args});
    }}
}}
""".format(pkg=m.package, name=m.name, comps=comps, args=args)


def _service(m: Module) -> str:
    name, repo = m.name, _lower(m.name) + "Repository"
    imports = {"com.example.catalog.common.web.NotFoundException", "java.util.List",
               "org.springframework.stereotype.Service", "org.springframework.transaction.annotation.Transactional"}
    deps = [("%sRepository" % name, repo)]
    extra = ""
    if m.variant in ("summary",):
        imports |= {"java.util.Map", "java.util.stream.Collectors"}
    if m.variant in ("recent",):
        imports |= {"java.util.Comparator"}
    if m.variant in ("archive", "close", "recent"):
        imports |= {"java.time.Duration", "java.time.Instant"}
    if m.reads_item:
        imports |= {"com.example.catalog.item.Item", "com.example.catalog.item.ItemRepository"}
        deps.append(("ItemRepository", "itemRepository"))
        extra += """
    @Transactional(readOnly = true)
    public {name}ItemView itemView(long id) {{
        {name} value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new {name}ItemView(id, value.getItemId(), itemName);
    }}
""".format(name=name)
    if m.reads_price:
        imports.add("com.example.catalog.pricing.ShelfPriceCalculator")
        deps.append(("ShelfPriceCalculator", "shelfPriceCalculator"))
        extra += """
    @Transactional(readOnly = true)
    public {name}PriceView priceView(long id) {{
        {name} value = find(id);
        if (value.getItemId() == null) {{
            return new {name}PriceView(id, null, 0L);
        }}
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new {name}PriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }}
""".format(name=name)
    if m.reads_category:
        imports |= {"com.example.catalog.category.Category", "com.example.catalog.category.CategoryRepository",
                    "com.example.catalog.category.CategoryService"}
        deps += [("CategoryRepository", "categoryRepository"), ("CategoryService", "categoryService")]
        extra += """
    @Transactional(readOnly = true)
    public {name}Badge badge(long categoryId) {{
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new {name}Badge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }}
""".format(name=name)
    variant = {
        "close": """
    @Transactional
    public {name}Response close(long id) {{
        {name} value = find(id);
        value.close();
        return {name}Response.from(value);
    }}

    @Transactional(readOnly = true)
    public List<{name}Response> byStatus(String status) {{
        return {repo}.findByStatus(status).stream().map({name}Response::from).toList();
    }}

    @Transactional
    public int sweep() {{
        Instant cutoff = Instant.now().minus(Duration.ofDays({days}));
        int closed = 0;
        for ({name} value : {repo}.findByStatus("OPEN")) {{
            if (value.getCreatedAt().isBefore(cutoff)) {{
                value.close();
                closed++;
            }}
        }}
        return closed;
    }}
""",
        "summary": """
    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {{
        return {repo}.findAll().stream()
                .collect(Collectors.groupingBy({name}::getStatus, Collectors.counting()));
    }}

    @Transactional(readOnly = true)
    public int sweep() {{
        return (int) {repo}.countByStatus("OPEN");
    }}
""",
        "recent": """
    @Transactional(readOnly = true)
    public List<{name}Response> recent(int limit) {{
        return {repo}.findAll().stream()
                .sorted(Comparator.comparing({name}::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map({name}Response::from)
                .toList();
    }}

    @Transactional(readOnly = true)
    public int sweep() {{
        Instant since = Instant.now().minus(Duration.ofDays({days}));
        return (int) {repo}.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }}
""",
        "archive": """
    @Transactional
    public int archiveOlderThan(int days) {{
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<{name}> old = {repo}.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        {repo}.deleteAll(old);
        return old.size();
    }}

    @Transactional
    public int sweep() {{
        return archiveOlderThan({days});
    }}
""",
    }[m.variant].format(name=name, repo=repo, days=_num(name + ":d", 7, 180))
    listener = ""
    if m.has_listener:
        listener = """
    @Transactional
    public {name}Response recordEvent(String payload) {{
        return {name}Response.from({repo}.save({name}.fromEvent(payload)));
    }}
""".format(name=name, repo=repo)
    fields = "".join("    private final %s %s;\n" % (t, v) for t, v in deps)
    params = ", ".join("%s %s" % (t, v) for t, v in deps)
    assigns = "".join("        this.%s = %s;\n" % (v, v) for _t, v in deps)
    args = ", ".join("request.%s()" % f for _t, f, _ in m.fields)
    head = "package %s;\n\n%s\n" % (m.package, "".join("import %s;\n" % i for i in sorted(imports)))
    return head + """@Service
public class {name}Service {{

{fields}
    public {name}Service({params}) {{
{assigns}    }}

    @Transactional
    public {name}Response create({name}Request request) {{
        return {name}Response.from({repo}.save(new {name}({args})));
    }}

    @Transactional(readOnly = true)
    public {name}Response get(long id) {{
        return {name}Response.from(find(id));
    }}

    @Transactional(readOnly = true)
    public List<{name}Response> list() {{
        return {repo}.findAll().stream().map({name}Response::from).toList();
    }}
{variant}{listener}{extra}
    private {name} find(long id) {{
        return {repo}.findById(id).orElseThrow(() -> new NotFoundException("{entity}", id));
    }}
}}
""".format(name=name, fields=fields, params=params, assigns=assigns, repo=repo, args=args, variant=variant,
           listener=listener, extra=extra, entity=m.name)


def _controller(m: Module) -> str:
    name, svc = m.name, _lower(m.name) + "Service"
    imports = {"java.util.List", "org.springframework.web.bind.annotation.GetMapping",
               "org.springframework.web.bind.annotation.PathVariable",
               "org.springframework.web.bind.annotation.PostMapping",
               "org.springframework.web.bind.annotation.RequestBody",
               "org.springframework.web.bind.annotation.RequestMapping",
               "org.springframework.web.bind.annotation.RestController"}
    deps = [("%sService" % name, svc)]
    endpoints = ""
    if m.variant == "close":
        imports |= {"org.springframework.web.bind.annotation.PatchMapping",
                    "org.springframework.web.bind.annotation.RequestParam"}
        endpoints += """
    @PatchMapping("/{{id}}/close")
    public {name}Response close(@PathVariable long id) {{
        return {svc}.close(id);
    }}

    @GetMapping("/by-status")
    public List<{name}Response> byStatus(@RequestParam String status) {{
        return {svc}.byStatus(status);
    }}
"""
    elif m.variant == "summary":
        imports.add("java.util.Map")
        endpoints += """
    @GetMapping("/summary")
    public Map<String, Long> summary() {{
        return {svc}.countsByStatus();
    }}
"""
    elif m.variant == "recent":
        imports.add("org.springframework.web.bind.annotation.RequestParam")
        endpoints += """
    @GetMapping("/recent")
    public List<{name}Response> recent(@RequestParam(defaultValue = "20") int limit) {{
        return {svc}.recent(limit);
    }}
"""
    else:
        imports |= {"org.springframework.web.bind.annotation.DeleteMapping",
                    "org.springframework.web.bind.annotation.RequestParam"}
        endpoints += """
    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {{
        return {svc}.archiveOlderThan(days);
    }}
"""
    if m.reads_item:
        endpoints += """
    @GetMapping("/{{id}}/item")
    public {name}ItemView item(@PathVariable long id) {{
        return {svc}.itemView(id);
    }}
"""
    if m.reads_price:
        endpoints += """
    @GetMapping("/{{id}}/price")
    public {name}PriceView price(@PathVariable long id) {{
        return {svc}.priceView(id);
    }}
"""
    if m.reads_category:
        endpoints += """
    @GetMapping("/badges/{{categoryId}}")
    public {name}Badge badge(@PathVariable long categoryId) {{
        return {svc}.badge(categoryId);
    }}
"""
    if m.has_maintenance:
        imports |= {"org.springframework.web.bind.annotation.RequestParam"}
        deps.append(("%sMaintenance" % name, _lower(name) + "Maintenance"))
        endpoints += """
    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {{
        return {low}Maintenance.expireStale(days);
    }}
"""
    if m.reads_catalog_table:
        imports |= {"org.springframework.web.bind.annotation.RequestParam"}
        deps.append(("%sCatalogStats" % name, _lower(name) + "CatalogStats"))
        endpoints += """
    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {{
        return {low}CatalogStats.countItemsFrom(minPriceCents);
    }}
"""
    fields = "".join("    private final %s %s;\n" % (t, v) for t, v in deps)
    params = ", ".join("%s %s" % (t, v) for t, v in deps)
    assigns = "".join("        this.%s = %s;\n" % (v, v) for _t, v in deps)
    head = "package %s;\n\n%s\n" % (m.package, "".join("import %s;\n" % i for i in sorted(imports)))
    body = """@RestController
@RequestMapping("{path}")
public class {name}Controller {{

{fields}
    public {name}Controller({params}) {{
{assigns}    }}

    @GetMapping
    public List<{name}Response> list() {{
        return {svc}.list();
    }}

    @GetMapping("/{{id}}")
    public {name}Response get(@PathVariable long id) {{
        return {svc}.get(id);
    }}

    @PostMapping
    public {name}Response create(@RequestBody {name}Request request) {{
        return {svc}.create(request);
    }}
""" + endpoints + "}}\n"
    return head + body.format(path=m.path, name=name, fields=fields, params=params, assigns=assigns, svc=svc,
                              low=_lower(name))


def _job(m: Module) -> str:
    return """package {pkg};

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class {name}Job {{

    private static final Logger log = LoggerFactory.getLogger({name}Job.class);

    private final {name}Service {low}Service;

    public {name}Job({name}Service {low}Service) {{
        this.{low}Service = {low}Service;
    }}

    @Scheduled(cron = "{cron}")
    public void run() {{
        int touched = {low}Service.sweep();
        log.info("{noun} sweep touched {{}} rows", touched);
    }}
}}
""".format(pkg=m.package, name=m.name, low=_lower(m.name), cron=m.cron, noun=_cap(m.noun))


def _listener(m: Module) -> str:
    return """package {pkg};

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class {name}Listener {{

    private final {name}Service {low}Service;

    public {name}Listener({name}Service {low}Service) {{
        this.{low}Service = {low}Service;
    }}

    @KafkaListener(topics = "{topic}",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    public void onMessage(String payload) {{
        {low}Service.recordEvent(payload);
    }}
}}
""".format(pkg=m.package, name=m.name, low=_lower(m.name), topic=m.topic)


def _maintenance(m: Module) -> str:
    return """package {pkg};

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class {name}Maintenance {{

    private final JdbcTemplate jdbcTemplate;

    public {name}Maintenance(JdbcTemplate jdbcTemplate) {{
        this.jdbcTemplate = jdbcTemplate;
    }}

    @Transactional
    public int expireStale(int days) {{
        return jdbcTemplate.update(
                "UPDATE {table} SET status = 'EXPIRED' WHERE status = 'OPEN' AND created_at < DATEADD('DAY', ?, CURRENT_TIMESTAMP)",
                -Math.max(days, 1));
    }}
}}
""".format(pkg=m.package, name=m.name, table=m.table)


def _catalog_stats(m: Module) -> str:
    return """package {pkg};

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class {name}CatalogStats {{

    private final JdbcTemplate jdbcTemplate;

    public {name}CatalogStats(JdbcTemplate jdbcTemplate) {{
        this.jdbcTemplate = jdbcTemplate;
    }}

    public long countItemsFrom(long minPriceCents) {{
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM catalog_items WHERE price_cents >= ?", Long.class, minPriceCents);
        return count == null ? 0 : count;
    }}
}}
""".format(pkg=m.package, name=m.name)


def _record(m: Module, suffix: str, comps: str) -> str:
    return "package %s;\n\npublic record %s%s(%s) {\n}\n" % (m.package, m.name, suffix, comps)


def module_files(m: Module) -> Dict[str, str]:
    files = {
        m.name: _entity(m),
        m.name + "Repository": _repository(m),
        m.name + "Request": _request(m),
        m.name + "Response": _response(m),
        m.name + "Service": _service(m),
        m.name + "Controller": _controller(m),
    }
    if m.has_job:
        files[m.name + "Job"] = _job(m)
    if m.has_listener:
        files[m.name + "Listener"] = _listener(m)
    if m.has_maintenance:
        files[m.name + "Maintenance"] = _maintenance(m)
    if m.reads_catalog_table:
        files[m.name + "CatalogStats"] = _catalog_stats(m)
    if m.reads_item:
        files[m.name + "ItemView"] = _record(m, "ItemView", "long id, Long itemId, String itemName")
    if m.reads_price:
        files[m.name + "PriceView"] = _record(m, "PriceView", "long id, Long itemId, long priceCents")
    if m.reads_category:
        files[m.name + "Badge"] = _record(m, "Badge", "long categoryId, String categoryName, int percentOff")
    return {"%s/%s.java" % (m.dir, stem): text for stem, text in files.items()}


def generate(scale: int) -> Dict[str, str]:
    """The filler for one rung: the first modules whose lines reach (scale - 1) * BASE_LINES."""
    if scale not in SCALES:
        raise ValueError("scale must be one of %s" % (SCALES,))
    target = (scale - 1) * BASE_LINES
    out = {}  # type: Dict[str, str]
    lines = 0
    for m in modules():
        if lines >= target:
            break
        files = module_files(m)
        out.update(files)
        lines += sum(len(text.splitlines()) for text in files.values())
    if lines < target:
        raise ValueError("not enough modules for scale %d" % scale)
    return out


def main(argv: List[str]) -> int:
    parser = argparse.ArgumentParser(prog="generate.py")
    parser.add_argument("--scale", type=int, required=True, choices=SCALES)
    args = parser.parse_args(argv)
    files = generate(args.scale)
    if MANIFEST.is_file():
        for rel in json.loads(MANIFEST.read_text(encoding="utf-8"))["files"]:
            old = FIXTURE / rel
            if old.is_file():
                old.unlink()
    for rel, text in files.items():
        dest = FIXTURE / rel
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_text(text, encoding="utf-8")
    for d in sorted({(FIXTURE / rel).parent for rel in json.loads(MANIFEST.read_text())["files"]}
                    if MANIFEST.is_file() else [], reverse=True):
        if d.is_dir() and not any(d.iterdir()):
            d.rmdir()
    MANIFEST.write_text(json.dumps({"scale": args.scale, "files": sorted(files)}, indent=2) + "\n", encoding="utf-8")
    print("filler: scale %d, %d files, %d lines" % (
        args.scale, len(files), sum(len(t.splitlines()) for t in files.values())))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
