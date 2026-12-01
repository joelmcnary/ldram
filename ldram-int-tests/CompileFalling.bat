del /Q N:\ldram-pv\ldram-pv-claim\output\*
del N:\ldram-pv\ldram-pv-claim\movie\Falling.mp4
java -Dapplication.properties.location=c:/Code/ldram-int-tests/ldram.properties -jar c:/test/LDRAM.jar -b N:/ldram-pv/ldram-pv-claim/data -o N:/ldram-pv/ldram-pv-claim/output -m N:/ldram-pv/ldram-pv-claim/movie/Falling.mp4 -k  -rr N:/ldram-pv/ldram-pv-claim/monitor C:/Code/ldram-int-tests/GravityCheck.ldram