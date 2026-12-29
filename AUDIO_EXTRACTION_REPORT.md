# Extraction des mots des operations

Telechargement : https://en.arabicspeechcorpus.com/arabic-speech-corpus.zip
ERREUR :
Traceback (most recent call last):
  File "/home/runner/work/Sifr/Sifr/tools/extract_operation_words_ci.py", line 197, in run
    subprocess.run(["curl", "-L", "--retry", "3", "--max-time", "1800", "-o", ZIP, URL], check=True)
    ~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/usr/lib/python3.14/subprocess.py", line 578, in run
    raise CalledProcessError(retcode, process.args,
                             output=stdout, stderr=stderr)
subprocess.CalledProcessError: Command '['curl', '-L', '--retry', '3', '--max-time', '1800', '-o', '/tmp/asc/arabic-speech-corpus.zip', 'https://en.arabicspeechcorpus.com/arabic-speech-corpus.zip']' returned non-zero exit status 18.


Resultat : aucune installation.
