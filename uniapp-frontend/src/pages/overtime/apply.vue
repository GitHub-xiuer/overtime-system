<template>
  <view class="apply-container">
    <view class="card form-card">
      <view class="form-title">{{ isEdit ? '编辑加班申请' : '加班申请表' }}</view>

      <view class="form-item">
        <text class="label">账号名称</text>
        <input
          class="input"
          v-model="formData.applicantName"
          disabled
          placeholder="自动填充"
        />
      </view>

      <view class="form-item">
        <text class="label">职位</text>
        <input
          class="input"
          v-model="formData.position"
          disabled
          placeholder="自动填充"
        />
      </view>

      <view class="form-item">
        <text class="label">申请日期</text>
        <view class="picker" @click="openDatePicker">
          {{ formatDate(formData.applyDate) || '请选择日期' }}
        </view>
      </view>

      <view class="form-item">
        <text class="label">加班类型</text>
        <view class="picker" @click="canEdit && (showTypePicker = true)">
          {{ getTypeLabel(formData.overtimeType) || '请选择加班类型' }}
        </view>
      </view>

      <view class="form-item">
        <text class="label">预备加班时间</text>
        <view class="time-picker" @click="openStartTimePicker">
          {{ formData.startTime ? formatDateTime(formData.startTime) : '开始时间' }}
        </view>
        <view class="time-picker" @click="openEndTimePicker">
          {{ formData.endTime ? formatDateTime(formData.endTime) : '结束时间' }}
        </view>
      </view>

      <view class="form-item result-item">
        <text class="label">预备加班时长</text>
        <view class="result-value">
          <text class="hours">{{ calculateHours.toFixed(1) }}</text>
          <text class="unit">小时</text>
        </view>
      </view>

      <view class="form-item">
        <text class="label">实际加班时长</text>
        <view class="result-value">
          <text class="hours">{{ calculateHours.toFixed(1) }}</text>
          <text class="unit">小时</text>
        </view>
      </view>

      <view class="form-item">
        <text class="label">加班原因</text>
        <textarea
          class="textarea"
          v-model="formData.reason"
          placeholder="请输入加班原因"
          rows="3"
          :disabled="!canEdit"
        />
      </view>

      <view class="button-group" v-if="canEdit">
        <button class="save-draft-btn" @click="handleSaveDraft">保存草稿</button>
        <button class="submit-btn" @click="handleSubmit">提交审批</button>
      </view>
      <view class="button-group" v-else>
        <button class="submit-btn" @click="goBack">返回</button>
      </view>
    </view>

    <!-- 日期选择器（日历风格） -->
    <view v-if="showDatePicker" class="picker-overlay" @click="showDatePicker = false">
      <view class="calendar-modal" @click.stop>
        <view class="calendar-header">
          <text class="calendar-switch" @click="prevMonth">‹</text>
          <text class="calendar-title">{{ calendarYear }}年{{ calendarMonth }}月</text>
          <text class="calendar-switch" @click="nextMonth">›</text>
        </view>
        <view class="calendar-week">
          <text class="week-item">日</text>
          <text class="week-item">一</text>
          <text class="week-item">二</text>
          <text class="week-item">三</text>
          <text class="week-item">四</text>
          <text class="week-item">五</text>
          <text class="week-item">六</text>
        </view>
        <view class="calendar-grid">
          <text
            v-for="(day, i) in calendarDays"
            :key="i"
            class="day-cell"
            :class="{
              'day-empty': !day.value,
              'day-today': day.isToday,
              'day-selected': day.isSelected
            }"
            @click="selectDate(day)"
          >{{ day.value }}</text>
        </view>
        <view class="calendar-footer">
          <button class="calendar-cancel" @click="showDatePicker = false">取消</button>
          <button class="calendar-confirm" @click="selectToday">今天</button>
        </view>
      </view>
    </view>

    <!-- 加班类型选择器 -->
    <view v-if="showTypePicker" class="picker-overlay" @click="showTypePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showTypePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmType">确定</text>
        </view>
        <view class="type-list">
          <view
            v-for="type in overtimeTypes"
            :key="type.value"
            class="type-item"
            :class="{ active: formData.overtimeType === type.value }"
            @click="formData.overtimeType = type.value"
          >
            {{ type.label }}
          </view>
        </view>
      </view>
    </view>

    <!-- 开始时间选择器（日历+时间） -->
    <view v-if="showStartTimePicker" class="picker-overlay" @click="showStartTimePicker = false">
      <view class="calendar-modal" @click.stop>
        <view class="calendar-header">
          <text class="calendar-switch" @click="prevMonthTime('start')">‹</text>
          <text class="calendar-title">{{ timeCalendar.year }}年{{ timeCalendar.month }}月</text>
          <text class="calendar-switch" @click="nextMonthTime('start')">›</text>
        </view>
        <view class="calendar-week">
          <text class="week-item">日</text>
          <text class="week-item">一</text>
          <text class="week-item">二</text>
          <text class="week-item">三</text>
          <text class="week-item">四</text>
          <text class="week-item">五</text>
          <text class="week-item">六</text>
        </view>
        <view class="calendar-grid">
          <text
            v-for="(day, i) in timeCalendar.days"
            :key="i"
            class="day-cell"
            :class="{
              'day-empty': !day.value,
              'day-today': day.isToday,
              'day-selected': day.isSelected
            }"
            @click="selectDateTime(day, 'start')"
          >{{ day.value }}</text>
        </view>
        <view class="time-row">
          <text class="time-label">时：</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '00'}" @click="timeCalendar.hour = '00'">00</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '01'}" @click="timeCalendar.hour = '01'">01</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '02'}" @click="timeCalendar.hour = '02'">02</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '03'}" @click="timeCalendar.hour = '03'">03</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '04'}" @click="timeCalendar.hour = '04'">04</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '05'}" @click="timeCalendar.hour = '05'">05</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '06'}" @click="timeCalendar.hour = '06'">06</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '07'}" @click="timeCalendar.hour = '07'">07</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '08'}" @click="timeCalendar.hour = '08'">08</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '09'}" @click="timeCalendar.hour = '09'">09</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '10'}" @click="timeCalendar.hour = '10'">10</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '11'}" @click="timeCalendar.hour = '11'">11</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '12'}" @click="timeCalendar.hour = '12'">12</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '13'}" @click="timeCalendar.hour = '13'">13</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '14'}" @click="timeCalendar.hour = '14'">14</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '15'}" @click="timeCalendar.hour = '15'">15</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '16'}" @click="timeCalendar.hour = '16'">16</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '17'}" @click="timeCalendar.hour = '17'">17</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '18'}" @click="timeCalendar.hour = '18'">18</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '19'}" @click="timeCalendar.hour = '19'">19</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '20'}" @click="timeCalendar.hour = '20'">20</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '21'}" @click="timeCalendar.hour = '21'">21</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '22'}" @click="timeCalendar.hour = '22'">22</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.hour === '23'}" @click="timeCalendar.hour = '23'">23</text>
        </view>
        <view class="time-row">
          <text class="time-label">分：</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '00'}" @click="timeCalendar.minute = '00'">00</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '01'}" @click="timeCalendar.minute = '01'">01</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '02'}" @click="timeCalendar.minute = '02'">02</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '03'}" @click="timeCalendar.minute = '03'">03</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '04'}" @click="timeCalendar.minute = '04'">04</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '05'}" @click="timeCalendar.minute = '05'">05</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '06'}" @click="timeCalendar.minute = '06'">06</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '07'}" @click="timeCalendar.minute = '07'">07</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '08'}" @click="timeCalendar.minute = '08'">08</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '09'}" @click="timeCalendar.minute = '09'">09</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '10'}" @click="timeCalendar.minute = '10'">10</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '11'}" @click="timeCalendar.minute = '11'">11</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '12'}" @click="timeCalendar.minute = '12'">12</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '13'}" @click="timeCalendar.minute = '13'">13</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '14'}" @click="timeCalendar.minute = '14'">14</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '15'}" @click="timeCalendar.minute = '15'">15</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '16'}" @click="timeCalendar.minute = '16'">16</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '17'}" @click="timeCalendar.minute = '17'">17</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '18'}" @click="timeCalendar.minute = '18'">18</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '19'}" @click="timeCalendar.minute = '19'">19</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '20'}" @click="timeCalendar.minute = '20'">20</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '21'}" @click="timeCalendar.minute = '21'">21</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '22'}" @click="timeCalendar.minute = '22'">22</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '23'}" @click="timeCalendar.minute = '23'">23</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '24'}" @click="timeCalendar.minute = '24'">24</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '25'}" @click="timeCalendar.minute = '25'">25</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '26'}" @click="timeCalendar.minute = '26'">26</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '27'}" @click="timeCalendar.minute = '27'">27</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '28'}" @click="timeCalendar.minute = '28'">28</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '29'}" @click="timeCalendar.minute = '29'">29</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '30'}" @click="timeCalendar.minute = '30'">30</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '31'}" @click="timeCalendar.minute = '31'">31</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '32'}" @click="timeCalendar.minute = '32'">32</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '33'}" @click="timeCalendar.minute = '33'">33</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '34'}" @click="timeCalendar.minute = '34'">34</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '35'}" @click="timeCalendar.minute = '35'">35</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '36'}" @click="timeCalendar.minute = '36'">36</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '37'}" @click="timeCalendar.minute = '37'">37</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '38'}" @click="timeCalendar.minute = '38'">38</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '39'}" @click="timeCalendar.minute = '39'">39</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '40'}" @click="timeCalendar.minute = '40'">40</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '41'}" @click="timeCalendar.minute = '41'">41</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '42'}" @click="timeCalendar.minute = '42'">42</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '43'}" @click="timeCalendar.minute = '43'">43</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '44'}" @click="timeCalendar.minute = '44'">44</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '45'}" @click="timeCalendar.minute = '45'">45</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '46'}" @click="timeCalendar.minute = '46'">46</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '47'}" @click="timeCalendar.minute = '47'">47</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '48'}" @click="timeCalendar.minute = '48'">48</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '49'}" @click="timeCalendar.minute = '49'">49</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '50'}" @click="timeCalendar.minute = '50'">50</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '51'}" @click="timeCalendar.minute = '51'">51</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '52'}" @click="timeCalendar.minute = '52'">52</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '53'}" @click="timeCalendar.minute = '53'">53</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '54'}" @click="timeCalendar.minute = '54'">54</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '55'}" @click="timeCalendar.minute = '55'">55</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '56'}" @click="timeCalendar.minute = '56'">56</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '57'}" @click="timeCalendar.minute = '57'">57</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '58'}" @click="timeCalendar.minute = '58'">58</text>
          <text class="time-item" :class="{'time-item-active': timeCalendar.minute === '59'}" @click="timeCalendar.minute = '59'">59</text>
        </view>
        <view class="calendar-footer">
          <button class="calendar-cancel" @click="showStartTimePicker = false">取消</button>
          <button class="calendar-confirm" @click="confirmDateTime('start')">确定</button>
        </view>
      </view>
    </view>

    <!-- 结束时间选择器（日历+时间） -->
    <view v-if="showEndTimePicker" class="picker-overlay" @click="showEndTimePicker = false">
      <view class="calendar-modal" @click.stop>
        <view class="calendar-header">
          <text class="calendar-switch" @click="prevMonthTime('end')">‹</text>
          <text class="calendar-title">{{ timeCalendarEnd.year }}年{{ timeCalendarEnd.month }}月</text>
          <text class="calendar-switch" @click="nextMonthTime('end')">›</text>
        </view>
        <view class="calendar-week">
          <text class="week-item">日</text>
          <text class="week-item">一</text>
          <text class="week-item">二</text>
          <text class="week-item">三</text>
          <text class="week-item">四</text>
          <text class="week-item">五</text>
          <text class="week-item">六</text>
        </view>
        <view class="calendar-grid">
          <text
            v-for="(day, i) in timeCalendarEnd.days"
            :key="i"
            class="day-cell"
            :class="{
              'day-empty': !day.value,
              'day-today': day.isToday,
              'day-selected': day.isSelected
            }"
            @click="selectDateTime(day, 'end')"
          >{{ day.value }}</text>
        </view>
        <view class="time-row">
          <text class="time-label">时：</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '00'}" @click="timeCalendarEnd.hour = '00'">00</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '01'}" @click="timeCalendarEnd.hour = '01'">01</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '02'}" @click="timeCalendarEnd.hour = '02'">02</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '03'}" @click="timeCalendarEnd.hour = '03'">03</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '04'}" @click="timeCalendarEnd.hour = '04'">04</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '05'}" @click="timeCalendarEnd.hour = '05'">05</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '06'}" @click="timeCalendarEnd.hour = '06'">06</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '07'}" @click="timeCalendarEnd.hour = '07'">07</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '08'}" @click="timeCalendarEnd.hour = '08'">08</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '09'}" @click="timeCalendarEnd.hour = '09'">09</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '10'}" @click="timeCalendarEnd.hour = '10'">10</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '11'}" @click="timeCalendarEnd.hour = '11'">11</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '12'}" @click="timeCalendarEnd.hour = '12'">12</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '13'}" @click="timeCalendarEnd.hour = '13'">13</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '14'}" @click="timeCalendarEnd.hour = '14'">14</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '15'}" @click="timeCalendarEnd.hour = '15'">15</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '16'}" @click="timeCalendarEnd.hour = '16'">16</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '17'}" @click="timeCalendarEnd.hour = '17'">17</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '18'}" @click="timeCalendarEnd.hour = '18'">18</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '19'}" @click="timeCalendarEnd.hour = '19'">19</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '20'}" @click="timeCalendarEnd.hour = '20'">20</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '21'}" @click="timeCalendarEnd.hour = '21'">21</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '22'}" @click="timeCalendarEnd.hour = '22'">22</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.hour === '23'}" @click="timeCalendarEnd.hour = '23'">23</text>
        </view>
        <view class="time-row">
          <text class="time-label">分：</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '00'}" @click="timeCalendarEnd.minute = '00'">00</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '01'}" @click="timeCalendarEnd.minute = '01'">01</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '02'}" @click="timeCalendarEnd.minute = '02'">02</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '03'}" @click="timeCalendarEnd.minute = '03'">03</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '04'}" @click="timeCalendarEnd.minute = '04'">04</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '05'}" @click="timeCalendarEnd.minute = '05'">05</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '06'}" @click="timeCalendarEnd.minute = '06'">06</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '07'}" @click="timeCalendarEnd.minute = '07'">07</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '08'}" @click="timeCalendarEnd.minute = '08'">08</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '09'}" @click="timeCalendarEnd.minute = '09'">09</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '10'}" @click="timeCalendarEnd.minute = '10'">10</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '11'}" @click="timeCalendarEnd.minute = '11'">11</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '12'}" @click="timeCalendarEnd.minute = '12'">12</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '13'}" @click="timeCalendarEnd.minute = '13'">13</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '14'}" @click="timeCalendarEnd.minute = '14'">14</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '15'}" @click="timeCalendarEnd.minute = '15'">15</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '16'}" @click="timeCalendarEnd.minute = '16'">16</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '17'}" @click="timeCalendarEnd.minute = '17'">17</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '18'}" @click="timeCalendarEnd.minute = '18'">18</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '19'}" @click="timeCalendarEnd.minute = '19'">19</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '20'}" @click="timeCalendarEnd.minute = '20'">20</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '21'}" @click="timeCalendarEnd.minute = '21'">21</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '22'}" @click="timeCalendarEnd.minute = '22'">22</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '23'}" @click="timeCalendarEnd.minute = '23'">23</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '24'}" @click="timeCalendarEnd.minute = '24'">24</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '25'}" @click="timeCalendarEnd.minute = '25'">25</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '26'}" @click="timeCalendarEnd.minute = '26'">26</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '27'}" @click="timeCalendarEnd.minute = '27'">27</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '28'}" @click="timeCalendarEnd.minute = '28'">28</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '29'}" @click="timeCalendarEnd.minute = '29'">29</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '30'}" @click="timeCalendarEnd.minute = '30'">30</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '31'}" @click="timeCalendarEnd.minute = '31'">31</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '32'}" @click="timeCalendarEnd.minute = '32'">32</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '33'}" @click="timeCalendarEnd.minute = '33'">33</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '34'}" @click="timeCalendarEnd.minute = '34'">34</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '35'}" @click="timeCalendarEnd.minute = '35'">35</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '36'}" @click="timeCalendarEnd.minute = '36'">36</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '37'}" @click="timeCalendarEnd.minute = '37'">37</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '38'}" @click="timeCalendarEnd.minute = '38'">38</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '39'}" @click="timeCalendarEnd.minute = '39'">39</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '40'}" @click="timeCalendarEnd.minute = '40'">40</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '41'}" @click="timeCalendarEnd.minute = '41'">41</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '42'}" @click="timeCalendarEnd.minute = '42'">42</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '43'}" @click="timeCalendarEnd.minute = '43'">43</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '44'}" @click="timeCalendarEnd.minute = '44'">44</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '45'}" @click="timeCalendarEnd.minute = '45'">45</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '46'}" @click="timeCalendarEnd.minute = '46'">46</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '47'}" @click="timeCalendarEnd.minute = '47'">47</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '48'}" @click="timeCalendarEnd.minute = '48'">48</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '49'}" @click="timeCalendarEnd.minute = '49'">49</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '50'}" @click="timeCalendarEnd.minute = '50'">50</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '51'}" @click="timeCalendarEnd.minute = '51'">51</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '52'}" @click="timeCalendarEnd.minute = '52'">52</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '53'}" @click="timeCalendarEnd.minute = '53'">53</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '54'}" @click="timeCalendarEnd.minute = '54'">54</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '55'}" @click="timeCalendarEnd.minute = '55'">55</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '56'}" @click="timeCalendarEnd.minute = '56'">56</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '57'}" @click="timeCalendarEnd.minute = '57'">57</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '58'}" @click="timeCalendarEnd.minute = '58'">58</text>
          <text class="time-item" :class="{'time-item-active': timeCalendarEnd.minute === '59'}" @click="timeCalendarEnd.minute = '59'">59</text>
        </view>
        <view class="calendar-footer">
          <button class="calendar-cancel" @click="showEndTimePicker = false">取消</button>
          <button class="calendar-confirm" @click="confirmDateTime('end')">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user.js'
import { request } from '@/utils/request.js'

const userStore = useUserStore()

// 编辑模式的 id
const editId = ref(null)
const isEdit = computed(() => {
  return editId.value !== null &&
         editId.value !== undefined &&
         editId.value !== '' &&
         editId.value !== 'undefined'
})

// 是否为查看模式
const isViewOnly = ref(false)

// 是否可编辑
const canEdit = computed(() => {
  if (isViewOnly.value) return false
  if (!isEdit.value) return true
  return formData.value.status === 'DRAFT'
})

const showDatePicker = ref(false)
const showTypePicker = ref(false)
const showStartTimePicker = ref(false)
const showEndTimePicker = ref(false)

// === 日期选择器（日历风格） ===
const calendarYear = ref(new Date().getFullYear())
const calendarMonth = ref(new Date().getMonth() + 1)
const calendarDays = ref([])

function buildCalendar() {
  const year = calendarYear.value
  const month = calendarMonth.value
  const firstDay = new Date(year, month - 1, 1)
  const startWeekDay = firstDay.getDay()
  const daysInMonth = new Date(year, month, 0).getDate()
  const today = new Date()
  const sel = formData.value.applyDate ? new Date(formData.value.applyDate) : null

  const cells = []
  for (let i = 0; i < startWeekDay; i++) cells.push({ value: '' })
  for (let d = 1; d <= daysInMonth; d++) {
    cells.push({
      value: d,
      year,
      month,
      isToday: today.getFullYear() === year && today.getMonth() === month - 1 && today.getDate() === d,
      isSelected: sel && sel.getFullYear() === year && sel.getMonth() === month - 1 && sel.getDate() === d
    })
  }
  while (cells.length % 7 !== 0) cells.push({ value: '' })
  calendarDays.value = cells
}

function openDatePicker() {
  if (!canEdit.value) return
  const d = formData.value.applyDate ? new Date(formData.value.applyDate) : new Date()
  calendarYear.value = d.getFullYear()
  calendarMonth.value = d.getMonth() + 1
  buildCalendar()
  showDatePicker.value = true
}

function prevMonth() {
  let m = calendarMonth.value - 1
  let y = calendarYear.value
  if (m < 1) { m = 12; y -= 1 }
  calendarMonth.value = m
  calendarYear.value = y
  buildCalendar()
}

function nextMonth() {
  let m = calendarMonth.value + 1
  let y = calendarYear.value
  if (m > 12) { m = 1; y += 1 }
  calendarMonth.value = m
  calendarYear.value = y
  buildCalendar()
}

function selectDate(day) {
  if (!day.value) return
  formData.value.applyDate = new Date(day.year, day.month - 1, day.value)
  showDatePicker.value = false
}

function selectToday() {
  const t = new Date()
  formData.value.applyDate = t
  showDatePicker.value = false
}

// === 开始/结束时间 —— 日历+时间选择 ===
const timeCalendar = reactive({
  year: new Date().getFullYear(),
  month: new Date().getMonth() + 1,
  days: [],
  hour: '09',
  minute: '00',
  selectedDate: null
})

const timeCalendarEnd = reactive({
  year: new Date().getFullYear(),
  month: new Date().getMonth() + 1,
  days: [],
  hour: '18',
  minute: '00',
  selectedDate: null
})

function buildTimeCalendar(which) {
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  const year = target.year
  const month = target.month
  const firstDay = new Date(year, month - 1, 1)
  const startWeekDay = firstDay.getDay()
  const daysInMonth = new Date(year, month, 0).getDate()
  const today = new Date()
  const sel = target.selectedDate ? new Date(target.selectedDate) : null

  const cells = []
  for (let i = 0; i < startWeekDay; i++) cells.push({ value: '' })
  for (let d = 1; d <= daysInMonth; d++) {
    cells.push({
      value: d,
      year,
      month,
      isToday: today.getFullYear() === year && today.getMonth() === month - 1 && today.getDate() === d,
      isSelected: sel && sel.getFullYear() === year && sel.getMonth() === month - 1 && sel.getDate() === d
    })
  }
  while (cells.length % 7 !== 0) cells.push({ value: '' })
  target.days = cells
}

function openStartTimePicker() {
  if (!canEdit.value) return
  const d = formData.value.startTime ? new Date(formData.value.startTime) : new Date()
  timeCalendar.year = d.getFullYear()
  timeCalendar.month = d.getMonth() + 1
  timeCalendar.hour = d.getHours().toString().padStart(2, '0')
  timeCalendar.minute = d.getMinutes().toString().padStart(2, '0')
  timeCalendar.selectedDate = `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
  buildTimeCalendar('start')
  showStartTimePicker.value = true
}

function openEndTimePicker() {
  if (!canEdit.value) return
  const d = formData.value.endTime ? new Date(formData.value.endTime) : new Date()
  timeCalendarEnd.year = d.getFullYear()
  timeCalendarEnd.month = d.getMonth() + 1
  timeCalendarEnd.hour = d.getHours().toString().padStart(2, '0')
  timeCalendarEnd.minute = d.getMinutes().toString().padStart(2, '0')
  timeCalendarEnd.selectedDate = `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
  buildTimeCalendar('end')
  showEndTimePicker.value = true
}

function prevMonthTime(which) {
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  let m = target.month - 1
  let y = target.year
  if (m < 1) { m = 12; y -= 1 }
  target.month = m
  target.year = y
  buildTimeCalendar(which)
}

function nextMonthTime(which) {
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  let m = target.month + 1
  let y = target.year
  if (m > 12) { m = 1; y += 1 }
  target.month = m
  target.year = y
  buildTimeCalendar(which)
}

function selectDateTime(day, which) {
  if (!day.value) return
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  target.selectedDate = `${day.year}-${String(day.month).padStart(2,'0')}-${String(day.value).padStart(2,'0')}`
  buildTimeCalendar(which)
}

function confirmDateTime(which) {
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  if (!target.selectedDate) {
    uni.showToast({ title: '请选择日期', icon: 'none' })
    return
  }
  const dt = `${target.selectedDate}T${target.hour}:${target.minute}:00`
  if (which === 'start') {
    formData.value.startTime = dt
    showStartTimePicker.value = false
  } else {
    formData.value.endTime = dt
    showEndTimePicker.value = false
  }
}

const overtimeTypes = [
  { label: '工作日加班', value: 'WORKDAY' },
  { label: '周末加班', value: 'WEEKEND' },
  { label: '法定节假日', value: 'HOLIDAY' }
]

const formData = ref({
  applicantName: '',
  position: '',
  applyDate: null,
  overtimeType: 'WORKDAY',
  startTime: '',
  endTime: '',
  reason: '',
  status: 'DRAFT'
})

const calculateHours = computed(() => {
  if (!formData.value.startTime || !formData.value.endTime) {
    return 0
  }
  const start = new Date(formData.value.startTime)
  const end = new Date(formData.value.endTime)
  if (isNaN(start.getTime()) || isNaN(end.getTime())) {
    return 0
  }
  const diffMin = (end.getTime() - start.getTime()) / (1000 * 60)
  if (diffMin <= 0) return 0
  return Math.ceil(diffMin / 30) * 0.5
})

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`
}

const formatDateTime = (dt) => {
  if (!dt) return ''
  const d = new Date(dt)
  const y = d.getFullYear()
  const m = (d.getMonth() + 1).toString().padStart(2, '0')
  const day = d.getDate().toString().padStart(2, '0')
  const h = d.getHours().toString().padStart(2, '0')
  const min = d.getMinutes().toString().padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

const getTypeLabel = (type) => {
  const t = overtimeTypes.find(item => item.value === type)
  return t ? t.label : ''
}

const confirmType = () => {
  showTypePicker.value = false
}

// 加载编辑数据
const loadEditData = async () => {
  try {
    const res = await request({
      url: `/overtime/${editId.value}`,
      method: 'GET'
    })

    formData.value.applicantName = res.applicantName || ''
    formData.value.position = res.position || ''
    formData.value.applyDate = res.applyDate ? new Date(res.applyDate) : null
    formData.value.overtimeType = res.overtimeType || 'WORKDAY'
    formData.value.startTime = res.startTime || ''
    formData.value.endTime = res.endTime || ''
    formData.value.reason = res.reason || ''
    formData.value.status = res.status || 'DRAFT'
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
}

const handleSaveDraft = async () => {
  if (!formData.value.reason) {
    uni.showToast({ title: '请输入加班原因', icon: 'none' })
    return
  }

  formData.value.status = 'DRAFT'
  try {
    if (isEdit.value) {
      await request({
        url: `/overtime/${editId.value}`,
        method: 'PUT',
        data: {
          ...formData.value,
          hours: calculateHours.value,
          actualHours: calculateHours.value
        }
      })
    } else {
      await request({
        url: '/overtime',
        method: 'POST',
        data: {
          ...formData.value,
          hours: calculateHours.value,
          actualHours: calculateHours.value
        }
      })
    }
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (e) {
    uni.showToast({ title: '保存失败', icon: 'none' })
  }
}

const handleSubmit = async () => {
  if (!formData.value.applyDate) {
    uni.showToast({ title: '请选择申请日期', icon: 'none' })
    return
  }
  if (!formData.value.startTime || !formData.value.endTime) {
    uni.showToast({ title: '请选择加班时间', icon: 'none' })
    return
  }
  if (calculateHours.value <= 0) {
    uni.showToast({ title: '结束时间必须大于开始时间', icon: 'none' })
    return
  }
  if (!formData.value.reason) {
    uni.showToast({ title: '请输入加班原因', icon: 'none' })
    return
  }

  formData.value.status = 'PENDING'
  try {
    if (isEdit.value) {
      await request({
        url: `/overtime/${editId.value}`,
        method: 'PUT',
        data: {
          ...formData.value,
          hours: calculateHours.value,
          actualHours: calculateHours.value
        }
      })
    } else {
      await request({
        url: '/overtime',
        method: 'POST',
        data: {
          ...formData.value,
          hours: calculateHours.value,
          actualHours: calculateHours.value
        }
      })
    }
    uni.showToast({ title: '提交成功', icon: 'success' })
    setTimeout(() => {
      uni.reLaunch({
        url: '/pages/index/index'
      })
    }, 1500)
  } catch (e) {
    uni.showToast({ title: '提交失败', icon: 'none' })
  }
}

const goBack = () => {
  uni.navigateBack()
}

onLoad((options) => {
  const userInfo = uni.getStorageSync('userInfo')
  if (userInfo) {
    formData.value.applicantName = userInfo.name || ''
    formData.value.position = userInfo.position || ''
  }

  if (options && options.view && options.view === 'true') {
    isViewOnly.value = true
  }

  if (options && options.id) {
    editId.value = options.id
    loadEditData()
  }
})
</script>

<style scoped>
.apply-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20rpx;
}

.card {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
}

.form-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 40rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #f0f0f0;
}

.form-item {
  margin-bottom: 30rpx;
}

.form-item .label {
  display: block;
  font-size: 28rpx;
  color: #333;
  margin-bottom: 16rpx;
  font-weight: 500;
}

.input {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.input:disabled {
  background: #f5f5f5;
  color: #999;
}

/* 日历弹窗 */
.picker-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.calendar-modal {
  width: 640rpx;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #eee;
}

.calendar-switch {
  font-size: 44rpx;
  color: #667eea;
  padding: 0 20rpx;
}

.calendar-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.calendar-week {
  display: flex;
  padding: 16rpx 0;
  background: #f8f9fa;
}

.week-item {
  flex: 1;
  text-align: center;
  font-size: 24rpx;
  color: #999;
}

.calendar-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 10rpx;
}

.day-cell {
  width: calc(100% / 7);
  height: 76rpx;
  line-height: 76rpx;
  text-align: center;
  font-size: 26rpx;
  color: #333;
  border-radius: 50%;
}

.day-empty {
  color: transparent;
}

.day-today {
  color: #667eea;
  font-weight: bold;
  border: 1rpx solid #667eea;
  box-sizing: border-box;
}

.day-selected {
  background: #667eea;
  color: #fff;
  font-weight: bold;
}

.day-today.day-selected {
  background: #667eea;
  color: #fff;
}

.calendar-footer {
  display: flex;
  gap: 20rpx;
  padding: 24rpx 32rpx 32rpx;
  border-top: 1rpx solid #eee;
}

.calendar-cancel,
.calendar-confirm {
  flex: 1;
  height: 72rpx;
  line-height: 72rpx;
  border-radius: 36rpx;
  font-size: 28rpx;
  border: none;
}

.time-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  padding: 12rpx 20rpx;
  gap: 10rpx;
}

.time-label {
  font-size: 26rpx;
  color: #666;
  margin-right: 10rpx;
}

.time-item {
  padding: 10rpx 20rpx;
  font-size: 26rpx;
  color: #333;
  background: #f5f5f5;
  border-radius: 8rpx;
}

.time-item-active {
  background: #667eea;
  color: #fff;
}

.calendar-cancel {
  background: #f5f5f5;
  color: #333;
}

.calendar-confirm {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.time-range {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.time-picker {
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #333;
  box-sizing: border-box;
  margin-bottom: 15rpx;
}

.time-separator {
  font-size: 28rpx;
  color: #666;
}

.result-item {
  background: #f8f9fa;
  padding: 24rpx;
  border-radius: 12rpx;
}

.result-value {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.result-value .hours {
  font-size: 56rpx;
  font-weight: bold;
  color: #667eea;
}

.result-value .unit {
  font-size: 28rpx;
  color: #666;
}

.textarea {
  width: 100%;
  padding: 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.button-group {
  display: flex;
  gap: 20rpx;
  margin-top: 40rpx;
}

.save-draft-btn {
  flex: 1;
  height: 88rpx;
  background: #f5f5f5;
  color: #333;
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
}

.submit-btn {
  flex: 1;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
  font-weight: bold;
}

.save-draft-btn::after,
.submit-btn::after {
  border: none;
}

.picker {
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  display: flex;
  align-items: center;
  color: #333;
  box-sizing: border-box;
}

.cancel-btn,
.confirm-btn {
  font-size: 28rpx;
}

.cancel-btn {
  color: #999;
}

.confirm-btn {
  color: #667eea;
  font-weight: bold;
}

.picker-content {
  width: 640rpx;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #eee;
}

.type-list {
  max-height: 400rpx;
  overflow-y: auto;
}

.type-item {
  padding: 30rpx;
  text-align: center;
  font-size: 28rpx;
  color: #333;
  border-bottom: 1rpx solid #f0f0f0;
}

.type-item.active {
  background: #f5f7fa;
  color: #667eea;
  font-weight: bold;
}
</style>
