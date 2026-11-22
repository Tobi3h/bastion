package bastion.ia;

import bastion.config.ConfigurationJeu;

/** Le Tacticien (US20) respecte le contrat de toute stratégie. */
class StrategieTacticienTest extends ContratStrategieRobot {

    @Override
    protected StrategieRobot creerStrategie() {
        return new StrategieTacticien(ConfigurationJeu.creerParDefaut());
    }
}
