'''
Техническое задание: ETL-пайплайн для открытых данных о погоде

Описание
Реализуйте ETL-процесс, который:
1. **Извлекает** данные о текущей погоде из открытого API (например,
https://open-meteo.com/
— бесплатный, без ключа).
2. **Трансформирует** их: выбирает только поля `temperature`, `wind_speed`, `precipitation` для заданного города (координаты: 55.7558, 37.6176 — Москва).
3. **Загружает** результат в CSV-файл с именем `weather_moscow_YYYYMMDD_HHMM.csv`, содержащий одну строку с текущими значениями и меткой времени запроса.

## Требования
- Использовать только стандартную библиотеку + `requests` (разрешено как единственная внешняя зависимость).
- Обработать возможные ошибки сети или недоступности API (возвратить `False` при ошибке).
- Функция должна возвращать `True` при успешной загрузке.
'''

from datetime import datetime
import os
import csv

import requests

API_ENDPOINT = "https://api.open-meteo.com/v1/forecast"
DEFAULT_PARAMS = {
    "latitude": 55.7558,
    "longitude": 37.6176,
    "current": ["temperature_2m", "precipitation_probability", "wind_speed_10m"],
    "timezone": "Europe/Moscow",
}


def run_weather_etl(output_dir: str) -> bool:
    try:
       load(transform(extract()), output_dir)
       return True
    except ChildProcessError:
        return False


def extract() -> dict:
    try:
        response = requests.get(API_ENDPOINT, DEFAULT_PARAMS, timeout=5)

        response.raise_for_status()

        return response.json()
    except requests.exceptions.HTTPError as e:
        print(f'Error: {e}')
        raise ChildProcessError

    except requests.exceptions.RequestException as e:
        print(f'Error: {e}')
        raise ChildProcessError

    except requests.exceptions.JSONDecodeError as e:
        print(f'Error: {e}')
        raise ChildProcessError


def transform(data: dict) -> list[list[str]]:
    temperature = data['current']['temperature_2m']
    precipitation = data['current']['precipitation_probability']
    wind_speed = data['current']['wind_speed_10m']
    time = data['current']['time']

    return [
        ['time', 'temperature', 'precipitation', 'wind_speed'],
        [time, temperature, precipitation, wind_speed],
    ]


def load(data: list[list[str]], output_dir: str):
    os.makedirs(output_dir, exist_ok=True)

    now = datetime.now()

    file_name = now.strftime("weather_moscow_%Y%m%d_%H%M.csv")

    file_path = os.path.join(output_dir, file_name)

    with open(file_path, mode='w', newline="") as file:
        writer = csv.writer(file)
        writer.writerows(data)
        return True


print(run_weather_etl('output_etl'))