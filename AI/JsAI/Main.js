var Action = Java.type('shipcraft.model.Action');
var ShipAI = Java.type('shipcraft.intrfc.ShipAI');

var JsAiImpl = Java.extend(ShipAI, {
  getShipName: function() { return 'JsAI'; },
  getTeamName: function() { return 'JsAITeam'; },
  getAction: function(myShipId, field, isTeamMatch) {
    return new Action('missile', 1, -1);
  }
});

new JsAiImpl();