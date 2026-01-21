package grant.umnik.soap.service;

import grant.umnik.soap.service.models.*;
import grant.umnik.soap.service.models.*;
import grant.umnik.soap.service.repositories.TrafficRegistrationCardRepository;
import grant.umnik.soap.service.repositories.UserRepository;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTextDirection;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTextDirection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

@Service
public class DocxWordService {

    private final UserRepository userRepository;
    private final TrafficRegistrationCardRepository trafficRegistrationCardRepository;



    @Autowired
    public DocxWordService(UserRepository userRepository, TrafficRegistrationCardRepository trafficRegistrationCardRepository) {
        this.userRepository = userRepository;
        this.trafficRegistrationCardRepository = trafficRegistrationCardRepository;
    }

    // Внутренний класс для хранения данных одного отчета (Context)
    // Это решает проблему многопоточности
    private static class ReportContext {
        String fio;
        int pointNumber;
        String pointKM;
        String registrationDate;
        String registrationStart;
        String registrationEnd;
        String organizationName;
        String inspectorPost;
        String inspectorFio;
        String dayOfWeek;
        Road road;
        Region region;
        int allQuantity;
        Map<String, Integer> carsMap = new HashMap<>();
    }

    @Transactional
    public byte[] generateDocxFile(String fileName, String userEmail, String trafficRegCardId) throws Exception {

        // 1. Подготовка данных
        ReportContext ctx = new ReportContext();
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new Exception("User not found"));
        TrafficRegistrationCard card = trafficRegistrationCardRepository.findById(trafficRegCardId).orElseThrow(() -> new Exception("Card not found"));

        fillContext(ctx, user, card);

        // 2. Генерация документа в память
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Заголовок
            XWPFParagraph paragraph = document.createParagraph();
            paragraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = paragraph.createRun();
            titleRun.setText("КАРТОЧКА");
            titleRun.setFontFamily("Times New Roman");
            titleRun.setFontSize(14);
            titleRun.setBold(true);

            addParagraph(document, "непосредственного учета движения", ParagraphAlignment.CENTER, true, 14);
            addParagraph(document, "", ParagraphAlignment.CENTER, false, 0);

            // Блок данных (берем из ctx)
            addInfoParagraph(document, "Организация", ctx.organizationName, ParagraphAlignment.LEFT, 14);
            addInfoParagraph(document, "Автомобильная дорога", ctx.road != null ? ctx.road.getName() : "", ParagraphAlignment.LEFT, 14);
            addUchPunct(document, "Учетный пункт №", ctx.pointNumber, ctx.pointKM, ParagraphAlignment.LEFT, 14);
            addInfoDateParagraph(document, "Дата проведения учета", ctx.registrationDate + "                                 " + ctx.dayOfWeek, ParagraphAlignment.LEFT, 14);
            addTimeUchot(document, "Время учета:               начало", ctx.registrationStart, ctx.registrationEnd, ParagraphAlignment.LEFT, 14);
            addParagraph(document, "", ParagraphAlignment.CENTER, false, 0);

            // Таблица 1
            XWPFTable table = document.createTable();
            createTableHeader(table, new String[]{"Вид автотранспорта", "Прямое и обратное движение"});
            for (Map.Entry<String, Integer> entry : ctx.carsMap.entrySet()) {
                createTableRow(table, new String[]{entry.getKey(), entry.getValue().toString()});
            }

            addParagraph(document, "", ParagraphAlignment.CENTER, false, 0);

            // Подписи
            addUchProvel(document, "Учет провел", "                                      / " + ctx.fio + " /", "(подпись)", "(Фамилия И.О.)");
            addUchProveril(document, "Проверил", ctx.inspectorPost + "/                 /" + ctx.inspectorFio + " /", "(должность)", "(подпись)", "(Фамилия И.О.)");
            addParagraph(document, "", ParagraphAlignment.LEFT, false, 0);

            // Таблица 2
            XWPFTable table2 = document.createTable();
            createTable2Header(table2, new String[]{"День, число и месяц учета", "Часы учета", "Автопоезда свыше 30 тонн", "Автопоезда 20 тонн", "Автопоезда маленькие",
                    "Грузовики больше 14 тонн", "Грузовики до 14 тонн", "Грузовики до 8 тонн", "Грузовики до 6 тонн", "Грузовики до 2 тонн", "Мотоциклы и мопеды",
                    "Легковые автомобили", "Автобусы", "Всего транспортных единиц"});

            // Заполнение строки таблицы 2 (осторожно с null в map, лучше использовать getOrDefault)
            createTable2Row(table2, new String[]{
                    ctx.registrationDate,
                    ctx.registrationStart + "-" + ctx.registrationEnd,
                    String.valueOf(ctx.carsMap.getOrDefault("Автопоезда свыше 30 тонн", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Автопоезда 20 тонн", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Автопоезда маленькие", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Грузовики больше 14 тонн", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Грузовики до 14 тонн", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Грузовики до 8 тонн", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Грузовики до 6 тонн", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Грузовики до 2 тонн", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Мотоциклы и мопеды", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Легковые автомобили", 0)),
                    String.valueOf(ctx.carsMap.getOrDefault("Автобусы", 0)),
                    String.valueOf(ctx.allQuantity)
            });

            // Запись в массив байтов вместо файла
            document.write(out);
            return out.toByteArray();
        }
    }

    private void fillContext(ReportContext ctx, User user, TrafficRegistrationCard card) {
        ctx.fio = user.getSurname() + " " + user.getFirstname().substring(0, 1).toUpperCase() + ". " + user.getPatronymic().substring(0, 1).toUpperCase() + ".";
        ctx.pointNumber = card.getPointNumber();
        ctx.pointKM = card.getPointKM();
        ctx.registrationDate = card.getRegistrationDate().toString();
        ctx.registrationStart = card.getRegistrationStart().toString();
        ctx.registrationEnd = card.getRegistrationEnd().toString();
        ctx.region = card.getRegion(); // Если нужно в контексте
        ctx.road = card.getRoad();
        ctx.organizationName = card.getOrganization() == null ? "" : card.getOrganization().getName();
        ctx.inspectorPost = card.getInspectorPost();
        ctx.inspectorFio = card.getInspectorFio();

        int dayOfWeekNum = card.getRegistrationDate().getDayOfWeek().getValue();
        ctx.dayOfWeek = DaysOfWeek.of(dayOfWeekNum).name();

        ctx.allQuantity = card.getAllQuantity();

        // Заполнение карты (упрощено для краткости)
        addToMapIfPositive(ctx.carsMap, "Автопоезда свыше 30 тонн", card.getRoadTrainOver30TonsQuantity());
        addToMapIfPositive(ctx.carsMap, "Автопоезда 20 тонн", card.getRoadTrain20TonsQuantity());
        addToMapIfPositive(ctx.carsMap, "Автопоезда маленькие", card.getSmallRoadTrainQuantity());
        addToMapIfPositive(ctx.carsMap, "Грузовики больше 14 тонн", card.getTruckOver14TonsQuantity());
        addToMapIfPositive(ctx.carsMap, "Грузовики до 14 тонн", card.getTruckUpTo14Tons());
        addToMapIfPositive(ctx.carsMap, "Грузовики до 8 тонн", card.getTruckUpTo8Tons());
        addToMapIfPositive(ctx.carsMap, "Грузовики до 6 тонн", card.getTruckUpTo6Tons());
        addToMapIfPositive(ctx.carsMap, "Грузовики до 2 тонн", card.getTruckUpTo2Tons());
        addToMapIfPositive(ctx.carsMap, "Мотоциклы и мопеды", card.getMotorcyclesAndMopedsQuantity());
        addToMapIfPositive(ctx.carsMap, "Легковые автомобили", card.getPassengerCarQuantity());
        addToMapIfPositive(ctx.carsMap, "Автобусы", card.getBusQuantity());
    }

    private void addToMapIfPositive(Map<String, Integer> map, String key, int value) {
        if (value >= 0) map.put(key, value);
    }

    private static void addParagraph(XWPFDocument document, String text, ParagraphAlignment alignment, boolean isBold, int fontSize) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(alignment);
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setFontFamily("Times New Roman");
        run.setFontSize(fontSize);
        run.setBold(isBold);
    }

    private static void addInfoParagraph(XWPFDocument document, String header, String text, ParagraphAlignment alignment, int fontSize) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(alignment);

        // Создаем Run для заголовка (жирный, без подчеркивания)
        XWPFRun runH = paragraph.createRun();
        runH.setBold(true);
        runH.setFontFamily("Times New Roman");
        runH.setFontSize(fontSize);
        runH.setText(header + ":");

        // Добавляем нужное количество пробелов для выравнивания (30 пробелов для отступа)
        for (int i = 0; i < 6; i++) {
            runH.setText(" ");
        }

        // Создаем Run для текста (подчеркнутый, не жирный)
        XWPFRun runT = paragraph.createRun();
        runT.setFontFamily("Times New Roman");
        runT.setFontSize(fontSize);
        runT.setBold(false);
        runT.setUnderline(UnderlinePatterns.SINGLE);
        runT.setText(text);
    }

    private static void addUchPunct(XWPFDocument document, String header, int num, String km, ParagraphAlignment alignment, int fontSize) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(alignment);

        // Создаем Run для заголовка (жирный, без подчеркивания)
        XWPFRun runH = paragraph.createRun();
        runH.setBold(true);
        runH.setFontFamily("Times New Roman");
        runH.setFontSize(fontSize);
        runH.setText(header + ":");

        // Добавляем нужное количество пробелов для выравнивания (30 пробелов для отступа)
        for (int i = 0; i < 6; i++) {
            runH.setText(" ");
        }

        // Создаем Run для текста (подчеркнутый, не жирный)
        XWPFRun runT = paragraph.createRun();
        runT.setFontFamily("Times New Roman");
        runT.setFontSize(fontSize);
        runT.setBold(false);
        runT.setUnderline(UnderlinePatterns.SINGLE);
        runT.setText("    " + num + "    ");

        XWPFRun runHa = paragraph.createRun();
        runHa.setBold(true);
        runHa.setFontFamily("Times New Roman");
        runHa.setFontSize(fontSize);
        runHa.setText("    на    ");

        XWPFRun runTKm = paragraph.createRun();
        runTKm.setFontFamily("Times New Roman");
        runTKm.setFontSize(fontSize);
        runTKm.setBold(false);
        runTKm.setUnderline(UnderlinePatterns.SINGLE);
        runTKm.setText("    " + km + "    ");

        XWPFRun runKm = paragraph.createRun();
        runKm.setBold(true);
        runKm.setFontFamily("Times New Roman");
        runKm.setFontSize(fontSize);
        runKm.setText("    км    ");
    }

    private static void addInfoDateParagraph(XWPFDocument document, String header, String text, ParagraphAlignment alignment, int fontSize) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(alignment);

        // Создаем Run для заголовка (жирный, без подчеркивания)
        XWPFRun runH = paragraph.createRun();
        runH.setBold(true);
        runH.setFontFamily("Times New Roman");
        runH.setFontSize(fontSize);
        runH.setText(header);

        // Добавляем нужное количество пробелов для выравнивания (30 пробелов для отступа)
        for (int i = 0; i < 6; i++) {
            runH.setText(" ");
        }

        // Создаем Run для текста (подчеркнутый, не жирный)
        XWPFRun runT = paragraph.createRun();
        runT.setFontFamily("Times New Roman");
        runT.setFontSize(fontSize);
        runT.setBold(false);
        runT.setUnderline(UnderlinePatterns.SINGLE);
        runT.setText(text);

        // Нижняя строка: пояснение (число, месяц, год) и (день недели)
        XWPFParagraph paragraphSub = document.createParagraph();
        paragraphSub.setAlignment(alignment);
        XWPFRun runSub = paragraphSub.createRun();
        runSub.setFontFamily("Times New Roman");
        runSub.setFontSize(fontSize - 2); // Чуть меньше шрифт
        runSub.setText("                                                   (число, месяц, год)                           (день недели)");
    }

    private static void addTimeUchot(XWPFDocument document, String header, String startTime, String endTime, ParagraphAlignment alignment, int fontSize) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(alignment);

        // Создаем Run для заголовка (жирный, без подчеркивания)
        XWPFRun runH = paragraph.createRun();
        runH.setBold(true);
        runH.setFontFamily("Times New Roman");
        runH.setFontSize(fontSize);
        runH.setText(header + ":");

        // Добавляем нужное количество пробелов для выравнивания (30 пробелов для отступа)
        for (int i = 0; i < 6; i++) {
            runH.setText(" ");
        }

        // Создаем Run для текста (подчеркнутый, не жирный)
        XWPFRun runT = paragraph.createRun();
        runT.setFontFamily("Times New Roman");
        runT.setFontSize(fontSize);
        runT.setBold(false);
        runT.setUnderline(UnderlinePatterns.SINGLE);
        runT.setText("    " + startTime + "    ");

        XWPFRun runHa = paragraph.createRun();
        runHa.setBold(true);
        runHa.setFontFamily("Times New Roman");
        runHa.setFontSize(fontSize);
        runHa.setText("    окончание    ");

        XWPFRun runTKm = paragraph.createRun();
        runTKm.setFontFamily("Times New Roman");
        runTKm.setFontSize(fontSize);
        runTKm.setBold(false);
        runTKm.setUnderline(UnderlinePatterns.SINGLE);
        runTKm.setText("    " + endTime + "    ");

        // Нижняя строка: пояснение (число, месяц, год) и (день недели)
        XWPFParagraph paragraphSub = document.createParagraph();
        paragraphSub.setAlignment(alignment);
        XWPFRun runSub = paragraphSub.createRun();
        runSub.setFontFamily("Times New Roman");
        runSub.setFontSize(fontSize - 2); // Чуть меньше шрифт
        runSub.setText("                                                                               (часы)                                         (часы)");

    }

    private void createTableHeader(XWPFTable table, String[] headers) {
        table.removeRow(0);
        table.setWidthType(TableWidthType.PCT);

        XWPFTableRow headerRow = table.createRow();
        for (int i = 0; i < headers.length; i++) {
            XWPFTableCell cell = headerRow.getCell(i);
            if (cell == null) {
                cell = headerRow.addNewTableCell();
            }
            cell.removeParagraph(0);
            XWPFParagraph paragraph = cell.addParagraph();
            paragraph.setAlignment(ParagraphAlignment.CENTER);

            XWPFRun run = paragraph.createRun();
            run.setText(headers[i]);
            run.setFontFamily("Times New Roman");
            run.setFontSize(14);
            run.setBold(i == 0);
        }
    }

    private void createTable2Header(XWPFTable table, String[] headers) {
        table.removeRow(0);
        table.setWidthType(TableWidthType.PCT);
        XWPFTableRow headerRow = table.createRow();
        for (int i = 0; i < headers.length; i++) {
            XWPFTableCell cell = headerRow.getCell(i);
            if (cell == null) {
                cell = headerRow.addNewTableCell();
            }

            CTTc ctTc = cell.getCTTc();
            CTTcPr ctTcPr = (ctTc.isSetTcPr()) ? ctTc.getTcPr() : ctTc.addNewTcPr();
            CTTextDirection textDirection = ctTcPr.isSetTextDirection() ? ctTcPr.getTextDirection() : ctTcPr.addNewTextDirection();
            textDirection.setVal(STTextDirection.BT_LR);

            headerRow.setHeight(3500);

            cell.removeParagraph(0);
            XWPFParagraph paragraph = cell.addParagraph();
            paragraph.setAlignment(ParagraphAlignment.CENTER);

            XWPFRun run = paragraph.createRun();
            run.setText(headers[i]);
            run.setFontFamily("Times New Roman");
            run.setFontSize(14);
            run.setBold(true);
        }
    }

    private void createTableRow(XWPFTable table, String[] values) {
        XWPFTableRow row = table.createRow();
        for (int i = 0; i < values.length; i++) {
            XWPFTableCell cell = row.getCell(i);
            if (cell == null) {
                cell = row.addNewTableCell();
            }
            cell.removeParagraph(0);
            XWPFParagraph paragraph = cell.addParagraph();
            paragraph.setAlignment(ParagraphAlignment.CENTER);

            XWPFRun run = paragraph.createRun();
            run.setText(values[i]);
            run.setFontFamily("Times New Roman");
            run.setFontSize(14);
            run.setBold(i == 0);
        }
    }

    private void createTable2Row(XWPFTable table, String[] values) {
        XWPFTableRow row = table.createRow();
        for (int i = 0; i < values.length; i++) {
            if (i == 0 || i == 1) {
                XWPFTableCell cell = row.getCell(i);

                CTTc ctTc = cell.getCTTc();
                CTTcPr ctTcPr = (ctTc.isSetTcPr()) ? ctTc.getTcPr() : ctTc.addNewTcPr();
                CTTextDirection textDirection = ctTcPr.isSetTextDirection() ? ctTcPr.getTextDirection() : ctTcPr.addNewTextDirection();
                textDirection.setVal(STTextDirection.BT_LR);

                row.setHeight(1500);
            }

            XWPFTableCell cell = row.getCell(i);
            if (cell == null) {
                cell = row.addNewTableCell();
            }
            cell.removeParagraph(0);
            XWPFParagraph paragraph = cell.addParagraph();
            paragraph.setAlignment(ParagraphAlignment.CENTER);

            XWPFRun run = paragraph.createRun();
            run.setText(values[i]);
            run.setFontFamily("Times New Roman");
            run.setFontSize(14);
        }
    }
    private void addUchProvel(XWPFDocument document, String header, String fio, String sub1, String sub2) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.LEFT);

        // Создаем Run для заголовка (жирный, без подчеркивания)
        XWPFRun runH = paragraph.createRun();
        runH.setBold(true);
        runH.setFontFamily("Times New Roman");
        runH.setFontSize(14);
        runH.setText(header);

        // Добавляем нужное количество пробелов для выравнивания (30 пробелов для отступа)
        for (int i = 0; i < 6; i++) {
            runH.setText(" ");
        }

        // Создаем Run для текста (подчеркнутый, не жирный)
        XWPFRun runT = paragraph.createRun();
        runT.setFontFamily("Times New Roman");
        runT.setFontSize(14);
        runT.setBold(true);
        runT.setUnderline(UnderlinePatterns.SINGLE);
        runT.setText(fio);

        // Нижняя строка: пояснение (число, месяц, год) и (день недели)
        XWPFParagraph paragraphSub = document.createParagraph();
        paragraphSub.setAlignment(ParagraphAlignment.LEFT);
        XWPFRun runSub = paragraphSub.createRun();
        runSub.setFontFamily("Times New Roman");
        runSub.setFontSize(12); // Чуть меньше шрифт
        runSub.setText("                                           " + sub1 + "                     " + sub2 + "      ");
    }

    private void addUchProveril(XWPFDocument document, String header, String dolFio, String sub1, String sub2, String sub3) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.LEFT);

        // Создаем Run для заголовка (жирный, без подчеркивания)
        XWPFRun runH = paragraph.createRun();
        runH.setBold(true);
        runH.setFontFamily("Times New Roman");
        runH.setFontSize(14);
        runH.setText(header);

        // Добавляем нужное количество пробелов для выравнивания (30 пробелов для отступа)
        for (int i = 0; i < 6; i++) {
            runH.setText(" ");
        }

        // Создаем Run для текста (подчеркнутый, не жирный)
        XWPFRun runT = paragraph.createRun();
        runT.setFontFamily("Times New Roman");
        runT.setFontSize(14);
        runT.setBold(true);
        runT.setUnderline(UnderlinePatterns.SINGLE);
        runT.setText(dolFio);

        // Нижняя строка: пояснение (число, месяц, год) и (день недели)
        XWPFParagraph paragraphSub = document.createParagraph();
        paragraphSub.setAlignment(ParagraphAlignment.LEFT);
        XWPFRun runSub = paragraphSub.createRun();
        runSub.setFontFamily("Times New Roman");
        runSub.setFontSize(12); // Чуть меньше шрифт
        runSub.setText("                                           " + sub1 + "                     " + sub2 + "      " + sub3);
    }
}