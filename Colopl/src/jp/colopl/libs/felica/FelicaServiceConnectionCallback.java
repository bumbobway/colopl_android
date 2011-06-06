package jp.colopl.libs.felica;

abstract public interface FelicaServiceConnectionCallback {
	abstract public void onFelicaServiceConnected();
	abstract public void onFelicaServiceDisconnected();
}
