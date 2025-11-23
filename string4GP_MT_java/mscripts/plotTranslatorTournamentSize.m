clear;
fileLoc = 'C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_ts_21_09_29\ts\';

trans_gs_10 = dlmread(strcat([fileLoc, '10\translator']), '\t');
trans_gs_30 = dlmread(strcat([fileLoc, '30\translator']), '\t');
trans_gs_50 = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_09_16\cedar\results_21_09_16\txt\', 'translator']), '\t');
trans_gs_100 = dlmread(strcat([fileLoc, '100\translator']), '\t');
trans_gs_250 = dlmread(strcat([fileLoc, '250\translator']), '\t');
trans_gs_500 = dlmread(strcat([fileLoc, '500\translator']), '\t');

max_indx = 5000;
trans_gs_50 = trans_gs_50(:, 1:max_indx);

trans_gs_10 = 1 - trans_gs_10./trans_gs_10(:,1);
trans_gs_30 = 1 - trans_gs_30./trans_gs_30(:,1);
trans_gs_50 = 1 - trans_gs_50./trans_gs_50(:,1);
trans_gs_100 = 1 - trans_gs_100./trans_gs_100(:,1);
trans_gs_250 = 1 - trans_gs_250./trans_gs_250(:,1);
trans_gs_500 = 1 - trans_gs_500./trans_gs_500(:,1);


m_trans_gs_10 = mean(trans_gs_10,1);
m_trans_gs_30 = mean(trans_gs_30,1);
m_trans_gs_50 = mean(trans_gs_50,1);
m_trans_gs_100 = mean(trans_gs_100,1);
m_trans_gs_250 = mean(trans_gs_250,1);
m_trans_gs_500 = mean(trans_gs_500,1);

indices = 1:max_indx;
plot(indices, m_trans_gs_10,'-', ...
    indices, m_trans_gs_30, '.', ...
    indices, m_trans_gs_50, '.-', ...
    indices, m_trans_gs_100, '--', ...
    indices, m_trans_gs_250, '.-', ...
    indices, m_trans_gs_500, '-.');
title('Evolution of a Translator: Tournament Size Variation');
xlabel('Number of Generations');
ylabel('Average of 30 executions');
legend('Tournament Size: 10', 'Tournament Size: 30', 'Tournament Size: 50', 'Tournament Size: 100', 'Tournament Size: 250', 'Tournament Size: 500');
