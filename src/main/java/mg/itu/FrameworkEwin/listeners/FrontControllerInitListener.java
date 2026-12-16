package mg.itu.FrameworkEwin.listeners;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebListener;
import mg.itu.FrameworkEwin.annotations.utils.Utils;
import mg.itu.FrameworkEwin.models.Mapping;
import mg.itu.FrameworkEwin.models.URLMethod;
import mg.itu.FrameworkEwin.spring.SpringContainer;

@WebListener
public class FrontControllerInitListener implements ServletContextListener {

    public static final String CONTROLLER_INSTANCES_ATTRIBUTE = "controllerInstances";

    public static Map<Class<?>, Object> createControllerInstances(List<String> controllerClassNames) {
        Map<Class<?>, Object> controllerInstances = new LinkedHashMap<>();
        
        for (String controllerClassName : controllerClassNames) {
            try {
                Class<?> controllerClass = Class.forName(controllerClassName);
                Object controllerInstance = controllerClass.getDeclaredConstructor().newInstance();
            if (SpringContainer.isInitialized()) {
                SpringContainer.autowire(controllerInstance);
            }
            controllerInstances.put(controllerClass, controllerInstance);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(
                        "Echec de l'initialisation du Framework Ewin : impossible d'instancier le contrôleur \""
                                + controllerClassName + "\".",
                        e);
            }
        }

        return controllerInstances;
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String nomPackage = sce.getServletContext().getInitParameter("controller-package");
        String beansPackage = sce.getServletContext().getInitParameter("beans-package");

        if (beansPackage != null && !beansPackage.isBlank()) {
            SpringContainer.init(beansPackage);
        }

        Utils utils = new Utils(nomPackage, "controller", "mg.itu.FrameworkEwin.annotations.controllers.MonControleur");
        try {
            List<String> controleurs = utils.scanControllers();
            Map<URLMethod, Mapping> mapURL = utils.mapMethod_Url();
            Map<Class<?>, Object> controllerInstances = createControllerInstances(controleurs);
            sce.getServletContext().setAttribute("listControlleur", controleurs);
            sce.getServletContext().setAttribute("MapURL", mapURL);
            sce.getServletContext().setAttribute(CONTROLLER_INSTANCES_ATTRIBUTE, controllerInstances);
            sce.getServletContext().setAttribute("controllers", controllerInstances);
        } catch (ServletException e) {
            throw new RuntimeException(
                    "Echec de l'initialisation du Framework Ewin : impossible de scanner "
                            + "les contrôleurs du package \"" + nomPackage + "\".",
                    e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}