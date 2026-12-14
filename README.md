# IscoT

Projeto de PCD 2026/27 — Daniel Silva (129859) e Afonso Ribeiro (129839).

## Compilar
javac -d bin $(find src -name "*.java")      # Linux/Mac
(no VS Code/IntelliJ: abrir a pasta e compilar normalmente)

## Executar (por esta ordem)
1. Servidor:           iscot.server.Server 8080
2. Decisor da área:    iscot.client.Decider localhost 8080 Kitchen
3. Atuadores:          iscot.client.Lamp | Ventilator | AirConditioner | Irrigation   localhost 8080 <Area>
4. Sensores:           iscot.client.LightSensor | TemperatureSensor | HumiditySensor | GroundMoistureSensor   localhost 8080 <Area>

Áreas: Kitchen, WC, LivingRoom, BedRoom, Garden.
Cada cliente recebe 3 argumentos: IP PORTO ÁREA (o servidor só recebe o PORTO).
Para cada área onde há sensores e atuadores tem de haver um Decider dessa área.

## Exemplo
Server 8080 → Decider localhost 8080 Kitchen → Lamp localhost 8080 Kitchen → LightSensor localhost 8080 Kitchen
Mexer no slider da luz acende/apaga a lâmpada.

## Porque é que os clientes recebem 3 argumentos e não 4
O enunciado indica `java iscot { IP PORT AreaDispositivo TipoDispositivo }`, ou seja, 4 argumentos, e o último seria o tipo (sensor, decisor ou atuador).

No nosso projeto cada tipo de cliente tem a sua própria classe com `main` (`Lamp`, `LightSensor`, `Decider`, ...). O tipo já está determinado pela classe que se executa, e cada uma envia o seu tipo ao servidor no `RegistrationEvent`. Passar o tipo também como argumento seria repetir informação, e permitia incoerências, como arrancar a classe `Lamp` com o tipo `SENSOR`.

Por isso cada cliente recebe `IP PORTO AREA`. A informação enviada ao servidor é a mesma do enunciado: tipo e área, mais o identificador de dispositivo que o servidor atribui. A docente confirmou que esta opção é aceitável.
