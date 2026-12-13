package com.cesur.valciro;

import com.cesur.valciro.data.config.DatabaseInitializer;
import com.cesur.valciro.data.config.DatasourceFactory;
import com.cesur.valciro.data.dao.CompanyDAO;
import com.cesur.valciro.business.services.InterviewService;
import com.cesur.valciro.data.repositories.InterviewRepository;
import com.cesur.valciro.data.dao.OfferDAO;
import com.cesur.valciro.presentation.ViewManager;
import com.cesur.valciro.data.config.SessionFactoryProvider;
import org.hibernate.SessionFactory;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;


public class EjercicioIntegradorRunnable extends Application {

    /**
     * Inicializa JavaFX
     */
    private SessionFactory sessionFactory;
    @Override
    public void start(Stage stage) throws IOException {
        DatabaseInitializer.init(DatasourceFactory.getDataSource());
        sessionFactory = //CAMBIOS HU14
                SessionFactoryProvider.getSessionFactory();
        Image appIcon = new Image(Objects
                .requireNonNull(getClass().getResourceAsStream("/com/cesur/valciro/JobflowLogo.png"))
        );
        stage.getIcons().add(appIcon);
        ViewManager.setStage(stage);
        ViewManager.setDAOs(
                new CompanyDAO(DatasourceFactory.getDataSource()),
                new OfferDAO(DatasourceFactory.getDataSource()),
                new InterviewService(
                        sessionFactory,
                        new InterviewRepository()
                )
        );
        ViewManager.changeToWithInjection("offer-view", "Jobflow: Candidaturas");
        stage.show();
    }

    @Override //CAMBIOS HU14
    public void stop() {

        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}