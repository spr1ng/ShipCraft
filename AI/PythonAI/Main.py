from shipcraft.ai.ship import DefaultShipAI
from shipcraft.model import Action

class PythonAI(DefaultShipAI):
    def getAction(self, myShipId, field, isTeamMatch):
        return Action('move')

    def getShipName(self):
        return 'PythonShip'

    def getTeamName(self):
        return 'PythonShipTeam'

ai = PythonAI()
ai
    
