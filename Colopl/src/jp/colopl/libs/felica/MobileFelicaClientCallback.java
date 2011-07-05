package jp.colopl.libs.felica;

import com.felicanetworks.mfc.AppInfo;

abstract public interface MobileFelicaClientCallback {
	abstract public void successActivateFelica();
	abstract public void failActivateFelica(int id, String msg, AppInfo otherAppInfo);
}
