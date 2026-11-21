package bastion.ia;

import bastion.config.ConfigurationJeu;

/** Le Chasseur (US20) respecte le contrat de toute stratégie. */
class StrategieChasseurTest extends ContratStrategieRobot {

    @Override
    protected StrategieRobot creerStrategie() {
        return new StrategieChasseur(ConfigurationJeu.creerParDefaut());
    }
}
