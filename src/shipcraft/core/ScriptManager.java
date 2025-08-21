/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package shipcraft.core;

import java.io.FileReader;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.Vector;
import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import static shipcraft.core.Config.*;
import static shipcraft.utils.Utils.*;
import shipcraft.intrfc.ShipAI;
import shipcraft.view.SplashScreen;

import static java.lang.System.*;

/**
 * @version $Id: ScriptManager.java 76 2010-06-23 02:05:43Z spr1ng $
 * @author stream, spr1ng
 */
public class ScriptManager {

    private ScriptManager() {
    }

    /**
     * Регистрируем открытый API для всех доступных скриптовых движков.
     * @param engine
     */
    @SuppressWarnings("CallToThreadDumpStack")
    public static void registerAPI(ScriptEngine engine) {
        
            //            engine.put("ShipMoveLeft", new Action("move", MOVE_LEFT, MOVE_0));
            //            engine.put("ShipMoveLeftUp", new Action("move", MOVE_LEFT, MOVE_UP));
            //            engine.put("ShipMoveLeftDown", new Action("move", MOVE_LEFT, MOVE_DOWN));
            //            engine.put("ShipMoveUp", new Action("move", MOVE_0, MOVE_UP));
            //            engine.put("ShipMoveDown", new Action("move", MOVE_0, MOVE_DOWN));
            //            engine.put("ShipMoveRight", new Action("move", MOVE_RIGHT, MOVE_0));
            //            engine.put("ShipMoveRightUp", new Action("move", MOVE_RIGHT, MOVE_UP));
            //            engine.put("ShipMoveRightDown", new Action("move", MOVE_RIGHT, MOVE_DOWN));
            //            engine.put("ShipStandBy", new Action("move", MOVE_0, MOVE_0));
            //
            //            engine.put("MissileMoveLeft", new Action("missile", MOVE_LEFT, MOVE_0));
            //            engine.put("MissileMoveLeftUp", new Action("missile", MOVE_LEFT, MOVE_UP));
            //            engine.put("MissileMoveLeftDown", new Action("missile", MOVE_LEFT, MOVE_DOWN));
            //            engine.put("MissilepMoveUp", new Action("missile", MOVE_0, MOVE_UP));
            //            engine.put("MissileMoveDown", new Action("missile", MOVE_0, MOVE_DOWN));
            //            engine.put("MissileMoveRight", new Action("missile", MOVE_RIGHT, MOVE_0));
            //            engine.put("MissileMoveRightUp", new Action("missile", MOVE_RIGHT, MOVE_UP));
            //            engine.put("MissileMoveRightDown", new Action("missile", MOVE_RIGHT, MOVE_DOWN));
            //            engine.put("MissileStandBy", new Action("missile", MOVE_0, MOVE_0));
            //
            //            engine.put("IncreaseArmor", new Action("armor++"));
            //            engine.put("IncreaseRegen", new Action("regen++"));
            //
            //            engine.put("IncreaseWidth", new Action("width++"));
            //            engine.put("DecreaseWidth", new Action("width--"));
            //
            //            engine.put("IncreaseHeight", new Action("height++"));
            //            engine.put("DecreaseHeight", new Action("height--"));
            //            engine.put("IncreaseMissile", new Action("missile++"));
            //            engine.put("IncreaseMissile", new Action("missile++"));
    }

    /** Returns file extension (without the leading dot) from a file name. */
    private static String getExtensionFromFileName(String fileName) {
        String ext = fileName.replaceFirst(".*[.]", "");
        return (ext != null) ? ext.toLowerCase() : "";
    }

    /** Creates a ScriptEngine for the given extension using the app classloader. */
    private static ScriptEngine getEngineForExtension(String extension) {
        ScriptEngineManager manager = new ScriptEngineManager(ScriptManager.class.getClassLoader());
        ScriptEngine engine = manager.getEngineByExtension(extension);
        if (engine == null && ("js".equalsIgnoreCase(extension) || "javascript".equalsIgnoreCase(extension))) {
            // Try Nashorn explicitly by name
            engine = manager.getEngineByName("nashorn");
        }
        return engine;
    }

    /** Performs engine-specific preparation (e.g., Rhino JS compatibility). */
    private static void prepareEngine(ScriptEngine engine, String extension) {
        if ("js".equalsIgnoreCase(extension) || "javascript".equalsIgnoreCase(extension)) {
            try {
                java.io.InputStream compat = ScriptManager.class.getClassLoader()
                        .getResourceAsStream("org/mozilla/javascript/resources/mozilla_compat.js");
                if (compat != null) {
                    java.io.InputStreamReader reader = new java.io.InputStreamReader(
                            compat, java.nio.charset.StandardCharsets.UTF_8);
                    engine.eval(reader);
                    reader.close();
                }
            } catch (Exception ignore) {
                // Best-effort compatibility; proceed even if it fails
            }
        }
    }

    /** Tries to adapt the evaluated script result (or common variables) to ShipAI. */
    private static ShipAI adaptToShipAI(ScriptEngine engine, Object evalResult) {
        ShipAI ai = null;
        if (evalResult instanceof ShipAI) {
            return (ShipAI) evalResult;
        }
        if (engine instanceof Invocable) {
            Invocable invocable = (Invocable) engine;
            if (evalResult != null) {
                ai = invocable.getInterface(evalResult, ShipAI.class);
                if (ai != null) return ai;
            }
            // Minimal, cleaner fallback: look for a standardized global name only
            Object candidate = engine.get("ai");
            if (candidate != null) {
                ShipAI adapted = invocable.getInterface(candidate, ShipAI.class);
                if (adapted != null) return adapted;
            }
        }
        return null;
    }

    /** Performs a minimal runtime validation to ensure required methods are callable. */
    private static boolean isWellFormedShipAI(ShipAI ai) {
        try {
            String name = ai.getShipName();
            String team = ai.getTeamName();
            return name != null && team != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Возвращает путь к главному классу указанного интеллекта
     * @param aiFolderPath
     * @return
     */
    public static String getAiMainName(String aiFolderPath){
        FilenameFilter filter = new FilenameFilter() {
            public boolean accept(File dir, String name) {
                name = name.replaceFirst("[.].*", "");
                return name.equalsIgnoreCase(SCRIPT_MAIN);
            }
        };
        String[] fileNameList = new File(aiFolderPath).list(filter);
        if (fileNameList == null || fileNameList.length == 0) {
            return null;
        }
        return  fileNameList[0];
    }

    public static String getAiMainPath(String aiName){
        String aiFolderPath = getAiFolderPath(aiName);
        String aiMainName = getAiMainName(aiFolderPath);
        if (aiMainName == null) {
            return null;
        }
        String aiMainPath = aiFolderPath + "/" + aiMainName;
        return aiMainPath;
    }

    /**
     * Возвращает путь к папке указанного AI
     * @param aiName
     * @return
     */
    public static String getAiFolderPath(String aiName){
        return AI_PATH + "/" + aiName;
    }

    /**
     *
     * @param aiName
     * @deprecated пока решили отказаться от md5 проверок =)
     * @return
     */
    public static String getAiMD5(String aiName){
        String aiMainPath = getAiMainPath(aiName);
        String fileContext = getFileContext(aiMainPath);
        String md5 = getMD5digest(fileContext);
        return md5;
    }

    /**
     * Возвращает объект, реализующий интерфейс ShipAI
     * @param aiName путь к папке с CorpusAI
     * @return
     * @throws java.lang.Exception
     */
    public static ShipAI getValidAi(String aiName) {
        try {
            String aiFolderPath = getAiFolderPath(aiName);
            String aiMainName = getAiMainName(aiFolderPath);
            if (aiMainName == null) {
                out.println("--> " + aiName + " [skipped: main script not found]");
                return null;
            }

            String extension = getExtensionFromFileName(aiMainName);
            ScriptEngine engine = getEngineForExtension(extension);
            if (engine == null) {
                out.println("--> " + aiName + " [skipped: no ScriptEngine for *." + extension + "]");
                return null;
            }

            registerAPI(engine);
            prepareEngine(engine, extension);

            try (FileReader reader = new FileReader(aiFolderPath + "/" + aiMainName)) {
                Object evalResult = engine.eval(reader);
                ShipAI ai = null;
                if (REQUIRE_SCRIPT_IMPLEMENTS_SHIP_AI) {
                    // Strict mode: only accept direct ShipAI implementations (no proxies, no globals)
                    if (evalResult instanceof ShipAI) {
                        ai = (ShipAI) evalResult;
                    } else {
                        out.println("--> " + aiName + " [skipped: script must implement ShipAI]");
                        return null;
                    }
                } else {
                    // Backward-compatible adaptive mode
                    ai = adaptToShipAI(engine, evalResult);
                }
                if (ai == null || !isWellFormedShipAI(ai)) {
                    out.println("--> " + aiName + " [skipped: invalid ShipAI]");
                    return null;
                }
                out.println("--> " + aiName + " [loaded]");
                return ai;
            } catch (IOException io) {
                io.printStackTrace();
                return null;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } catch (Error er){
            er.printStackTrace();
            return null;
        }
    }

    private static String[] getFolders(String path) {
        File folders = new File(path);
        if (!folders.exists()) {
            log.warning("Path to AI folder is not set");
            return null;
        }
        return folders.list(new FilenameFilter() {
            public boolean accept(File dir, String name) {
                return new File(dir, name).isDirectory();
            }
        });
    }

    public static Vector<String> getAiNamesList() {
        Vector<String> aiNameList = new Vector<String>();
        String aiFolders[] = getFolders(AI_PATH);
        int maxProgr = 50;//Кол-во процентов (на прогрес баре), отводимых под загрузку скриптовых АИ
        int length = (aiFolders == null) ? 0 : aiFolders.length;
        int dPos = (length > 0) ? Math.max(1, maxProgr / length) : 1;//прирощение прогрес бара
        if (aiFolders != null) {
            for (String folderPath : aiFolders) {
                //Если найден корректный SCRIPT_MAIN класс
                ShipAI aiName = getValidAi(folderPath);
                if (aiName != null) {
                    aiNameList.add(folderPath);
                }
                SplashScreen.increasePositionPercent(dPos);
            }
        }
        return aiNameList;
    }

}
