from pathlib import Path
import sys,subprocess
from concurrent.futures import ThreadPoolExecutor
root=Path(__file__).resolve().parent
def render(key):
 return subprocess.run([sys.executable,str(root/'conferir_paginas.py'),str(root/'exportacoes'/f'{key}.pdf'),key],check=True).returncode
with ThreadPoolExecutor(max_workers=2) as pool:list(pool.map(render,['usuarios','ambientes','recursos','reservas','regras']))
