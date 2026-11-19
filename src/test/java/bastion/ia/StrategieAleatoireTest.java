package bastion.ia;

/**
 * Tests de {@link StrategieAleatoire} : elle doit respecter le contrat de toute stratégie.
 */
class StrategieAleatoireTest extends ContratStrategieRobot {

    @Override
    protected StrategieRobot creerStrategie() {
        return new StrategieAleatoire();
    }
}
