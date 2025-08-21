local ShipAIClass = 'shipcraft.intrfc.ShipAI'
local ActionClass = 'shipcraft.model.Action'

return luajava.createProxy(ShipAIClass, {
  getShipName = function()
    return 'LuaShip'
  end,
  getTeamName = function()
    return 'LuaAI'
  end,
  getAction = function(corpusId, field, isTeamMatch)
    return luajava.newInstance(ActionClass, 'move')
  end
})